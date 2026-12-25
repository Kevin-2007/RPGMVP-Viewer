package com.kevin.rpgmvpviewer

import android.app.Activity
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.view.ViewGroup
import android.widget.*

class MainActivity : Activity() {
    private lateinit var keyInput: EditText
    private lateinit var status: TextView
    private lateinit var image: ImageView
    private var currentPng: ByteArray? = null
    private var pendingPng: ByteArray? = null
    private val prefs by lazy { getSharedPreferences("settings", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(18,18,18,18) }
        root.addView(TextView(this).apply { text="RPGMVP Viewer"; textSize=23f })
        keyInput = EditText(this).apply { hint="System.json 的 encryptionKey（32 位十六进制）"; setSingleLine(true); setText(prefs.getString("key","")) }
        root.addView(keyInput)
        root.addView(Button(this).apply { text="选择 / 打开 RPGMVP"; setOnClickListener { chooseFile() } })
        root.addView(Button(this).apply { text="解密并保存 PNG"; setOnClickListener { savePng() } })
        status = TextView(this).apply { text="可从 MT 管理器选择文件，尝试使用本应用打开。" }
        root.addView(status)
        image = ImageView(this).apply { adjustViewBounds=true; scaleType=ImageView.ScaleType.FIT_CENTER }
        root.addView(ScrollView(this).apply {
            addView(image, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,0,1f))
        setContentView(root)
        intent?.data?.let { loadUri(it) }
    }

    private fun chooseFile() {
        val picker = Intent(Intent.ACTION_OPEN_DOCUMENT).apply { addCategory(Intent.CATEGORY_OPENABLE); type="*/*" }
        startActivityForResult(picker,10)
    }

    @Deprecated("Compatibility")
    override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?) {
        super.onActivityResult(requestCode,resultCode,data)
        if(resultCode!=RESULT_OK) return
        when(requestCode) {
            10 -> data?.data?.let { loadUri(it) }
            11 -> {
                val uri=data?.data ?: return
                try {
                    contentResolver.openOutputStream(uri)?.use { it.write(pendingPng ?: byteArrayOf()) } ?: error("无法创建输出文件")
                    status.text="PNG 已保存"
                } catch(e:Exception) { status.text="保存失败："+e.message }
                finally { pendingPng=null }
            }
        }
    }

    private fun loadUri(uri:Uri) {
        try {
            val encrypted=contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: error("无法读取文件")
            val key=keyInput.text.toString()
            val png=RpgmvpDecryptor.decrypt(encrypted,key)
            currentPng=png
            prefs.edit().putString("key",key).apply()
            image.setImageBitmap(BitmapFactory.decodeByteArray(png,0,png.size))
            status.text="解密成功："+png.size+" bytes"
        } catch(e:Exception) {
            currentPng=null
            image.setImageDrawable(null)
            status.text="解密失败："+(e.message ?: "未知错误")
        }
    }

    private fun savePng() {
        val bytes=currentPng ?: run { Toast.makeText(this,"请先成功解密图片",Toast.LENGTH_SHORT).show(); return }
        pendingPng=bytes
        val create=Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE); type="image/png"; putExtra(Intent.EXTRA_TITLE,"decrypted.png")
        }
        startActivityForResult(create,11)
    }
}
