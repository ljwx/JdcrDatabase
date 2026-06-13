package com.jdcr.jdcrdatabase

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.lifecycleScope
import com.jdcr.jdcrbase.time.TimeUtils
import com.jdcr.jdcrdatabase.logcache.JdcrDBFeatLog
import com.jdcr.jdcrdatabase.ui.theme.JdcrDatabaseTheme
import com.jdcr.jdcrlog.JdcrLog
import com.jdcr.jdcrlog.JdcrLogBase
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        JdcrLogBase.dbServer = JdcrDBFeatLog
        JdcrLog.enable(true)
        for (i in 0..10) {
            JdcrLog.i("日志测试:$i")
        }
        lifecycleScope.launch {
            delay(2000)
            JdcrDBFeatLog.read(System.currentTimeMillis() - 115000, System.currentTimeMillis() + 12000)
                .onSuccess {
                    it.forEach {
                        Log.i(
                            "jdcr_database",
                            "从数据库读取的数据:${
                                TimeUtils.format(
                                    it.timestamp,
                                    true
                                )
                            }${it.message}"
                        )
                    }
                }
        }
        setContent {
            JdcrDatabaseTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    JdcrDatabaseTheme {
        Greeting("Android")
    }
}