package com.example.funzy.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.funzy.model.MemoryCard
import com.example.funzy.model.MemoryCardResponse
import com.example.funzy.repository.MemoryRepository
import com.example.funzy.repository.RetrofitInstance
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MemoryViewModel : ViewModel() {
    private val repository = MemoryRepository(RetrofitInstance.api)

    private val _cards = MutableStateFlow<List<MemoryCard>>(emptyList())
    val cards: StateFlow<List<MemoryCard>> = _cards.asStateFlow()

    private val _adminCards = MutableStateFlow<List<MemoryCardResponse>>(emptyList())
    val adminCards: StateFlow<List<MemoryCardResponse>> = _adminCards.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val operationSuccess = MutableSharedFlow<Boolean>()
    private val _currentLevel = MutableStateFlow(1)
    val currentLevel: StateFlow<Int> = _currentLevel.asStateFlow()

    private var firstSelectedId: Int? = null
    private var secondSelectedId: Int? = null
    private var isProcessing = false // Cờ chặn click khi đang delay

    fun fetchAdminCards() {
        viewModelScope.launch {
            repository.getCards().onSuccess { _adminCards.value = it }
        }
    }

    fun prepareGame(level: Int) {
        _currentLevel.value = level
        val count = when(level) {
            1 -> 2
            2 -> 8
            3 -> 18
            else -> 4
        }

        viewModelScope.launch {
            _isLoading.value = true
            // Reset trạng thái xử lý
            firstSelectedId = null
            secondSelectedId = null
            isProcessing = false

            repository.getCards().onSuccess { list ->
                if (list.isNotEmpty()) {
                    // Lấy ảnh tuần hoàn nếu list.size < count để tránh crash
                    val picked = (0 until count).map { list[it % list.size] }
                    val gameList = (picked + picked).shuffled().mapIndexed { i, c ->
                        MemoryCard(id = i, imageUrl = c.imageUrl, cardName = c.cardName)
                    }
                    _cards.value = gameList
                }
            }
            _isLoading.value = false
        }
    }

    fun onCardClick(card: MemoryCard) {
        // Chặn click nếu: đang xử lý delay, thẻ đã lật, thẻ đã khớp, hoặc click chính nó
        if (isProcessing || card.isFlipped || card.isMatched) return
        if (card.id == firstSelectedId) return

        val currentList = _cards.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == card.id }

        if (index != -1) {
            // Lật thẻ ngay lập tức trên UI
            currentList[index] = currentList[index].copy(isFlipped = true)
            _cards.value = currentList

            if (firstSelectedId == null) {
                firstSelectedId = card.id
            } else {
                secondSelectedId = card.id
                isProcessing = true // Bắt đầu delay so sánh, chặn mọi click khác
                checkMatch()
            }
        }
    }

    private fun checkMatch() {
        viewModelScope.launch {
            delay(800) // Thời gian cho bé nhìn hình

            val currentList = _cards.value.toMutableList()
            val firstIdx = currentList.indexOfFirst { it.id == firstSelectedId }
            val secondIdx = currentList.indexOfFirst { it.id == secondSelectedId }

            if (firstIdx != -1 && secondIdx != -1) {
                val firstCard = currentList[firstIdx]
                val secondCard = currentList[secondIdx]

                if (firstCard.cardName == secondCard.cardName) {
                    // Khớp: Cập nhật isMatched cho ĐÚNG 2 thẻ đó bằng ID
                    currentList[firstIdx] = firstCard.copy(isMatched = true)
                    currentList[secondIdx] = secondCard.copy(isMatched = true)
                } else {
                    // Không khớp: Úp xuống lại
                    currentList[firstIdx] = firstCard.copy(isFlipped = false)
                    currentList[secondIdx] = secondCard.copy(isFlipped = false)
                }
            }

            _cards.value = currentList

            // Reset ID lựa chọn
            firstSelectedId = null
            secondSelectedId = null
            isProcessing = false // Cho phép click tiếp

            // Kiểm tra thắng màn
            if (currentList.all { it.isMatched } && currentList.isNotEmpty()) {
                if (_currentLevel.value < 3) {
                    delay(500)
                    prepareGame(_currentLevel.value + 1)
                }
            }
        }
    }

    // Các hàm khác giữ nguyên nhưng thêm chặn isLoading nếu cần
    fun uploadAndSaveCard(uri: Uri, name: String) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.uploadImage(uri).onSuccess { url ->
                repository.addCard(name, url).onSuccess {
                    fetchAdminCards()
                    operationSuccess.emit(true)
                }
            }
            _isLoading.value = false
        }
    }

    fun deleteCard(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.deleteCard(id).onSuccess {
                fetchAdminCards()
            }
            _isLoading.value = false
        }
    }
}