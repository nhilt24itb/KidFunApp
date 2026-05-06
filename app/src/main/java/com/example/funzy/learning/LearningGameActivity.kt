package com.example.funzy.learning
import androidx.compose.foundation.lazy.items
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.funzy.MainActivity
import com.example.funzy.R
import com.example.funzy.repository.GameRepository

class LearningGameActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LearningGameScreen()
        }
    }

}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearningGameScreen(){
    val context= LocalContext.current
    val games= GameRepository.list
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center// can giua noi dung ben trong
                    ) {
                        Image(
                            painter = painterResource(id=R.drawable.logo2),
                            contentDescription = "Kidfun Logo",
                            modifier = Modifier.height(50.dp)
                        )
                    }
                },
                navigationIcon ={// noi dung nam ngoai cung ben trai
                    IconButton(onClick = {
                        val intent = Intent(context, MainActivity::class.java)
                        intent.flags= Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK// quay ve man hinh chinh va xoa cac man phia tren
                        context.startActivity(intent)// thuc thi viec chuyen man
                        (context as?  ComponentActivity)?.finish()// as: ep kieu an toan khong crash
                    }) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,// mui ten quay lai dang to day
                            contentDescription = "Back",
                            tint = Color.White// doi mau icon
                        )

                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF00BAFF)
                )

            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFADECFF))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(games){game -> LearningGameItemRow(
                iconRes=game.iconRes,
                label=game.name
            ){
                val intent= Intent(context,game.activityClass)
                context.startActivity(intent)
            }}
        }
    }
}
@Composable
fun LearningGameItemRow(iconRes: Int,label: String,onClick:() -> Unit ){
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable{ onClick()}
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,// chieu ngang
        verticalArrangement = Arrangement.Center// can giua theo chieu doc
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),// do cong
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),// bong
            colors = CardDefaults.cardColors(containerColor = Color(0xFF78DFFF))
        ) {
            Image(
                painter = painterResource(id= iconRes),
                contentDescription= label,
                modifier = Modifier
                    .size(300.dp)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
        }
        Spacer(modifier = Modifier.height(8.dp))//tạo khoảng cách dưới Card
    }

}