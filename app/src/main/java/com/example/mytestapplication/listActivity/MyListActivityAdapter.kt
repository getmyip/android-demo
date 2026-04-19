package com.example.mytestapplication.listActivity

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.text.Html
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ImageSpan
import android.util.DisplayMetrics
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.ImageLoader
import coil.load
import coil.request.ErrorResult
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.example.mytestapplication.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MyListActivityAdapter(private var data: List<ListActivityItem>): RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    companion object {
        const val TEXT_TYPE = 0
        const val IMAGE_TYPE = 1
        const val TEXT_IMAGE_TYPE = 2
    }
//    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
//        val text: TextView = view.findViewById(R.id.list_msg)
//        val img: ImageView = view.findViewById(R.id.list_img)
//    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): RecyclerView.ViewHolder {
        return when(viewType) {
            TEXT_IMAGE_TYPE -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.activity_list_item, parent, false)
    //                ViewHolder(view)
                TextImageViewHolder(view)
            }

            TEXT_TYPE -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.activity_list_item, parent, false)
    //                ViewHolder(view)
                TextViewHolder(view)
            }

            IMAGE_TYPE -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.activity_list_item, parent, false)
    //                ViewHolder(view)
                ImageViewHolder(view)
            }

            else -> throw IllegalArgumentException("Invalid type")
        }

    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = data[position]
        when(holder) {
            is TextViewHolder -> {
                val textItem = item as ListActivityItem.ListActivityTextItem
                val str = textItem.msg
                if (str?.contains("<") ?: false) {
                    val spanned = Html.fromHtml(str, Html.FROM_HTML_MODE_LEGACY)
                    // 替换默认换行或段落间距
                    val noExtraSpace = spanned.trimEnd()
                    holder.text.text = noExtraSpace
                } else {
                    holder.text.text = str
                }
                holder.bg.setBackgroundColor(Color.RED)
            }
            is TextImageViewHolder -> {
                val textImageItem = item as ListActivityItem.ListActivityTextImageItem
                val str = textImageItem.msg
                if (str?.contains("<") ?: false) {
//                    val spanned = Html.fromHtml(str, Html.FROM_HTML_MODE_LEGACY)
//                    // 替换默认换行或段落间距
//                    val noExtraSpace = spanned.trimEnd()
//                    holder.text.text = noExtraSpace
                    holder.text.setHtmlWithImagesAutoWidth(str)
//                    setHtmlWithImagesCoil(holder.text, str)
                } else {
                    holder.text.text = str
                }
                holder.img.load(textImageItem.img)
                holder.bg.setBackgroundColor(Color.GREEN)
            }
            is ImageViewHolder -> {
                val imageItem = item as ListActivityItem.ListActivityImgItem
                holder.img.load(imageItem.img)
                holder.text.text = ""
                holder.bg.setBackgroundColor(Color.BLUE)
            }
        }
    }

    override fun getItemCount(): Int {
        Log.i("getItemCount", "$data.size")
        return data.size
    }

    override fun getItemViewType(position: Int): Int {
        return when(data[position]) {
            is ListActivityItem.ListActivityImgItem -> IMAGE_TYPE
            is ListActivityItem.ListActivityTextItem -> TEXT_TYPE
            is ListActivityItem.ListActivityTextImageItem -> TEXT_IMAGE_TYPE
        }
    }

    class TextViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val text: TextView = view.findViewById(R.id.list_msg)
        var bg: View = view.findViewById(R.id.bg)
    }

    class TextImageViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val text: TextView = view.findViewById(R.id.list_msg)
        val img: ImageView = view.findViewById(R.id.list_img)
        var bg: View = view.findViewById(R.id.bg)
    }

    class ImageViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val img: ImageView = view.findViewById(R.id.list_img)
        val text: TextView = view.findViewById(R.id.list_msg)
        var bg: View = view.findViewById(R.id.bg)
    }

    fun TextView.setHtmlWithImagesAutoWidth(html: String) {
        val context = this.context
        val scope = CoroutineScope(Dispatchers.Main)

        // 解析 HTML
        val spanned: Spanned = Html.fromHtml(html, Html.FROM_HTML_MODE_LEGACY, null, null)
        val ssb = SpannableStringBuilder(spanned)

        // 获取屏幕宽度
        val metrics: DisplayMetrics = context.resources.displayMetrics
        val screenWidth = metrics.widthPixels - this.paddingLeft - this.paddingRight

        // 获取所有 <img> URL
        val urlList = Regex("<img\\s+[^>]*src=['\"]([^'\"]+)['\"][^>]*>")
            .findAll(html)
            .map { it.groupValues[1] }
            .toList()

        // 获取所有占位符索引（U+FFFC）
        val placeholderChar = '\uFFFC'
        val placeholderIndices = mutableListOf<Int>()
        for (i in ssb.indices) {
            if (ssb[i] == placeholderChar) placeholderIndices.add(i)
        }

        // 避免数量不匹配
        val count = minOf(urlList.size, placeholderIndices.size)

        for (i in 0 until count) {
            val url = urlList[i]
            val index = placeholderIndices[i]

            // 占位图
            val placeholder = context.getDrawable(android.R.drawable.picture_frame)!!
            placeholder.setBounds(0, 0, screenWidth / 2, screenWidth / 2)
            ssb.setSpan(ImageSpan(placeholder, ImageSpan.ALIGN_BOTTOM), index, index + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)

            // 异步加载网络图片
            scope.launch {
                val drawable = loadDrawable(context, url, screenWidth)
                if (drawable != null) {
                    // 自适应屏幕宽度
                    val ratio = drawable.intrinsicHeight.toFloat() / drawable.intrinsicWidth
                    val width = screenWidth
                    val height = (width * ratio).toInt()
                    drawable.setBounds(0, 0, width, height)

                    // 替换对应占位符
                    ssb.setSpan(ImageSpan(drawable, ImageSpan.ALIGN_BOTTOM), index, index + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    text = ssb.trimEnd()
                }
            }
        }

        this.text = ssb.trimEnd()
    }

    // Coil 异步加载 Drawable
    suspend fun loadDrawable(context: Context, url: String, screenWidth: Int): Drawable? {
        return withContext(Dispatchers.IO) {
            try {
                val loader = ImageLoader.Builder(context)
                    .crossfade(true)
                    .build()

                val request = ImageRequest.Builder(context)
                    .data(url)
                    .allowHardware(false)              // 禁用硬件位图，防止大图OOM
                    .size(screenWidth, screenWidth)    // 限制尺寸
                    .scale(coil.size.Scale.FIT)        // 按比例缩放
                    .addHeader("User-Agent", "Mozilla/5.0 (Android)")
                    .build()

                val result = loader.execute(request)  // 这是 suspend 函数，本身异步

                when (result) {
                    is SuccessResult -> {
                        Log.i("ImageLoad", "Loaded image size: ${result.drawable.intrinsicWidth} x ${result.drawable.intrinsicHeight}")
                        result.drawable
                    }
                    is ErrorResult -> {
                        Log.e("ImageLoadError", "Failed to load image from $url", result.throwable)
                        null
                    }
                    else -> null
                }
            } catch (e: Exception) {
                Log.e("ImageLoadException", "Exception loading image $url", e)
                null
            }
        }
    }

    // 去掉尾部空白
    fun CharSequence.trimEnd(): CharSequence {
        var end = length
        while (end > 0 && this[end - 1].isWhitespace()) end--
        return subSequence(0, end)
    }
}