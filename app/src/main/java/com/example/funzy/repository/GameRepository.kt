package com.example.funzy.repository

import com.example.funzy.model.GameInfo
import com.example.funzy.R
import com.example.funzy.learning.AlphabetGameActivity
import com.example.funzy.learning.CountingGameActivity
import com.example.funzy.learning.MemoryGameActivity

object GameRepository {
    val list = listOf(
        GameInfo(
            id = "counting",
            name = "Bé Tập Đếm",
            iconRes = R.drawable.betapdem,
            activityClass = CountingGameActivity::class.java
        ),
        GameInfo(
            id = "memory",
            name = "Thử tài trí nhớ",
            iconRes = R.drawable.thutaitrinho,
            activityClass = MemoryGameActivity::class.java
        ),
        GameInfo(
            id = "alphabet",
            name = "Học Chữ Cái",
            iconRes = R.drawable.behocchucai, // Thay bằng icon thực tế của bạn
            activityClass = AlphabetGameActivity::class.java
        )
    )
}