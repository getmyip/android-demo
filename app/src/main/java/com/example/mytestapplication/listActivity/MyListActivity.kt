package com.example.mytestapplication.listActivity

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mytestapplication.R

class MyListActivity: AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.i("MyListActivity", "onCreate")
        setContentView(R.layout.activity_list)
        val recyclerView = findViewById<RecyclerView>(R.id.chat_list)
        val list = listOf(
            ListActivityItem.ListActivityImgItem("https://static.wixstatic.com/media/973682_251bba244c28411b9e0bbe0b6270b705~mv2.webp/v1/fill/w_999,h_1125,al_c,q_85,enc_avif,quality_auto/973682_251bba244c28411b9e0bbe0b6270b705~mv2.webp"),
            ListActivityItem.ListActivityTextImageItem(getHtmlStr(), "https://static.wixstatic.com/media/973682_3f36bb5144c4474a912036702ca13837~mv2.jpg/v1/fill/w_1200,h_1524,al_c,q_85,enc_avif,quality_auto/973682_3f36bb5144c4474a912036702ca13837~mv2.jpg"),
            ListActivityItem.ListActivityTextItem("测试消息3"),
            ListActivityItem.ListActivityTextImageItem("测试消息4", "https://static.wixstatic.com/media/973682_251bba244c28411b9e0bbe0b6270b705~mv2.webp/v1/fill/w_999,h_1125,al_c,q_85,enc_avif,quality_auto/973682_251bba244c28411b9e0bbe0b6270b705~mv2.webp")
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = MyListActivityAdapter(list)
    }

    private fun getHtmlStr(): String {
        val str = """
            <h2>标题</h2>
<!-- 添加图片 -->

<img src="https://upload.wikimedia.org/wikipedia/commons/1/15/220728_GG_poleposition_266_%2853595169645%29.jpg" alt="描述文本" width="300" height="200">
<img src="https://images.napali.app/global/roxy-products/all/default/xlarge/ergx203376_roxy,w_xbym_frt1.jpg" alt="描述文本" width="300" height="200">
<p><font color='red'>红色文本</font>，

<u>下划线文本</u>，<strike>删除线文本</strike></p>
<p><b>加粗文本</b>，<i>斜体文本</i></p>
        """.trimIndent()
        return str
    }
}