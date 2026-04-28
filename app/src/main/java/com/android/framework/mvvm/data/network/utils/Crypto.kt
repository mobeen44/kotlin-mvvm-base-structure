package com.android.framework.mvvm.data.network.utils

import java.lang.Exception
import java.security.NoSuchAlgorithmException
import javax.crypto.Cipher
import javax.crypto.NoSuchPaddingException
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec
import kotlin.experimental.and

/**
 * Created by Saad on 11/26/2021.
 */
class Crypto {
    private val ivspec: IvParameterSpec
    private val keyspec: SecretKeySpec
    private var cipher: Cipher? = null
    @Throws(Exception::class)
    fun encrypt(text: String): ByteArray? {
        if (text == null || text.length == 0) return null
        var encrypted: ByteArray? = null
        encrypted = try {
            cipher!!.init(Cipher.ENCRYPT_MODE, keyspec, ivspec)
            cipher!!.doFinal(padString(text).toByteArray())
        } catch (e: Exception) {
            throw Exception("[encrypt] " + e.message)
        }
        return encrypted
    }

    @Throws(Exception::class)
    fun decrypt(code: String?): ByteArray? {
        if (code == null || code.length == 0) return null
        var decrypted: ByteArray? = null
        try {
            cipher!!.init(Cipher.DECRYPT_MODE, keyspec, ivspec)
            decrypted = cipher!!.doFinal(hexToBytes(code))
            //Remove trailing zeroes
            if (decrypted.size > 0) {
                var trim = 0
                for (i in decrypted.indices.reversed()) if (decrypted[i].equals(0)) trim++
                if (trim > 0) {
                    val newArray = ByteArray(decrypted.size - trim)
                    System.arraycopy(decrypted, 0, newArray, 0, decrypted.size - trim)
                    decrypted = newArray
                }
            }
        } catch (e: Exception) {
            throw Exception("[decrypt] " + e.message)
        }
        return decrypted
    }

    fun bytesToHex(buf: ByteArray?): String? {
        val chars = CharArray(2 * buf!!.size)
        for (i in buf.indices) {
            val v1 = (buf[i] and 0xF0.toByte()).toInt()
            val v2 = (buf[i] and 0x0F.toByte()).toInt()
            chars[i * 2] = HEX_CHARS[v1 ushr 4]
            chars[i * 2 + 1] = HEX_CHARS[v2 and 0x0F]
        }
        return String(chars)
    }

    fun hexToBytes(str: String?): ByteArray? {
        return if (str == null) {
            null
        } else if (str.length < 2) {
            null
        } else {
            val len = str.length / 2
            val buffer = ByteArray(len)
            for (i in 0 until len) {
                buffer[i] = str.substring(i * 2, i * 2 + 2).toInt(16).toByte()
            }
            buffer
        }
    }

    companion object {
        var HEX_CHARS = charArrayOf(
            '0',
            '1',
            '2',
            '3',
            '4',
            '5',
            '6',
            '7',
            '8',
            '9',
            'a',
            'b',
            'c',
            'd',
            'e',
            'f'
        )
        var iv = ""
        var SecretKey = ""
        open var instance: Crypto? = null

        open fun setInstance() {
            instance = Crypto()
        }


        private fun padString(source: String): String {
            var source = source
            val paddingChar = 0.toChar()
            val size = 16
            val x = source.length % size
            val padLength = size - x
            for (i in 0 until padLength) {
                source += paddingChar
            }
            return source
        }
    }

    init {
        ivspec = IvParameterSpec(iv.toByteArray())
        keyspec =
            SecretKeySpec(SecretKey.toByteArray(), "AES")
        try {
            cipher = Cipher.getInstance("AES/CBC/NoPadding")
        } catch (e: NoSuchAlgorithmException) { // TODO Auto-generated catch block
            e.printStackTrace()
        } catch (e: NoSuchPaddingException) { // TODO Auto-generated catch block
            e.printStackTrace()
        }
    }
}