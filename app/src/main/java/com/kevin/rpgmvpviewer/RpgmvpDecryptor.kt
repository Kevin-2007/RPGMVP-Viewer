package com.kevin.rpgmvpviewer
object RpgmvpDecryptor {
    private val pngSignature = byteArrayOf(0x89.toByte(),0x50,0x4e,0x47,0x0d,0x0a,0x1a,0x0a)
    fun decrypt(input: ByteArray, keyHex: String): ByteArray {
        val clean = keyHex.trim().replace(" ", "")
        require(clean.length == 32 && clean.all { it.digitToIntOrNull(16) != null }) { "密钥必须是 32 位十六进制字符串" }
        require(input.size > 32) { "文件太小或不是有效的 RPGMVP 文件" }
        require(String(input,0,5,Charsets.US_ASCII) == "RPGMV") { "文件头不是 RPGMV" }
        val key = ByteArray(16) { i -> clean.substring(i*2,i*2+2).toInt(16).toByte() }
        val output = input.copyOfRange(16,input.size)
        for (i in 0 until minOf(16,output.size)) output[i] = (output[i].toInt() xor key[i].toInt()).toByte()
        require(output.size >= 8 && output.copyOfRange(0,8).contentEquals(pngSignature)) { "解密结果不是 PNG，请检查 encryptionKey。" }
        return output
    }
}
