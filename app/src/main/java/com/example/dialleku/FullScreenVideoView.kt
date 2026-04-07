package com.example.dialleku

import android.content.Context
import android.util.AttributeSet
import android.widget.VideoView

class FullScreenVideoView : VideoView {
    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet) : super(context, attrs)
    constructor(context: Context, attrs: AttributeSet, defStyle: Int) : super(context, attrs, defStyle)

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = getDefaultSize(0, widthMeasureSpec)
        val height = getDefaultSize(0, heightMeasureSpec)
        
        // Logik Center Inside:
        // Kita kekalkan nisbah aspek asal supaya muka tidak penyek.
        // Jika anda mahu ia memenuhi ruang (tetapi terpotong sikit atas bawah), 
        // kita panggil setMeasuredDimension(width, height)
        // Tetapi untuk elakkan nampak "buruk/penyek", kita biarkan super.onMeasure buat kerja dia.
        
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
    }
}
