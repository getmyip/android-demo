package com.example.mytestapplication.listActivity

// 列表item
sealed class ListActivityItem {
    data class ListActivityTextImageItem (
        val msg: String?,
        var img: String?
    ): ListActivityItem()

    data class ListActivityTextItem (
        val msg: String?
    ): ListActivityItem()

    data class ListActivityImgItem (
        val img: String?
    ): ListActivityItem()
}
