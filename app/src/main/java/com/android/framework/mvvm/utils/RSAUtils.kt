package com.android.framework.mvvm.utils

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.util.Base64
import android.util.Log
import com.android.framework.mvvm.constent.AppConst
import org.bouncycastle.asn1.ASN1Integer
import org.bouncycastle.asn1.ASN1Sequence
import java.math.BigInteger
import java.security.KeyFactory
import java.security.MessageDigest
import java.security.NoSuchAlgorithmException
import java.security.PublicKey
import java.security.spec.RSAPublicKeySpec
import java.security.spec.X509EncodedKeySpec
import javax.crypto.Cipher

class RSAUtils {
     companion object {

         @Throws(Exception::class)
         fun encrypt(plaintext: String, publicKey: PublicKey): String? {
             //encrypt the hashkey into RAS encryption
             Log.v("@public", publicKey.toString())
             val cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding")
             cipher.init(Cipher.ENCRYPT_MODE, publicKey)
             val encryptedBytes = cipher.doFinal(plaintext.toByteArray())
             //convert encrypted key into hex
             Log.v("@public", bytesToHex(encryptedBytes)!!)
             return bytesToHex(encryptedBytes)
         }

         fun getEncryptedHashKeyInHexFormat(mContext: Context): String{
             val info: PackageInfo
             try {
                 info = mContext.packageManager.getPackageInfo(
                     mContext.applicationContext.packageName,
                     PackageManager.GET_SIGNATURES
                 )
                 for (signature in info.signatures) {
                     val md: MessageDigest
                     md = MessageDigest.getInstance("SHA")
                     md.update(signature.toByteArray())
                     val hash_key = String(Base64.encode(md.digest(), 0))

                     return encrypt(hash_key.trim()
                         .replace("\n", ""),
                         decodePublicKey(AppConst.PUBLIC_KEY)!!
                     ).toString()
                 }
             } catch (e1: PackageManager.NameNotFoundException) {
             } catch (e: NoSuchAlgorithmException) {
                 e.printStackTrace()
             } catch (e: Exception) {
                 e.printStackTrace()
             }
             return ""
         }


         fun bytesToHex(bytes: ByteArray): String? {
             val hexStringBuilder = StringBuilder()
             for (b in bytes) {
                 // Convert each byte to its hexadecimal representation
                 hexStringBuilder.append(String.format("%02X", b))
             }
             return hexStringBuilder.toString()
         }

         fun getDecodedKey(publicKey: String?): String {
             val decodedBytes =
                 Base64.decode(publicKey, Base64.DEFAULT)
             // Convert the decoded bytes to a string
             val decodedString = String(decodedBytes)
             return decodedString.replace("-----BEGIN PUBLIC KEY-----", "")
                 .replace("-----END PUBLIC KEY-----", "")
                 .replace("-----BEGIN RSA PUBLIC KEY-----", "")
                 .replace("-----END RSA PUBLIC KEY-----", "")
                 .replace("\n", "")
         }

         @Throws(Exception::class)
         fun decodePublicKey(pk: String): PublicKey? {
             var isSimplePublic = true
             if (pk.contains("-----BEGIN RSA PUBLIC KEY-----")) {
                 isSimplePublic = false
             }
             // Remove the extra  string from public key
             val publicKeyString = getDecodedKey(pk)
             Log.v("@public string ", publicKeyString)
             return if (isSimplePublic) {
                 val publicBytes = Base64.decode(publicKeyString, Base64.DEFAULT)
                 val keySpec = X509EncodedKeySpec(publicBytes)
                 val keyFactory = KeyFactory.getInstance("RSA")
                 //Convert string public key into PublicKey Class
                 keyFactory.generatePublic(keySpec)
             } else {
                 val keyBytes = Base64.decode(publicKeyString, Base64.DEFAULT)
                 val seq: ASN1Sequence = ASN1Sequence.getInstance(keyBytes)
                 val modulus: BigInteger = ASN1Integer.getInstance(seq.getObjectAt(0)).getValue()
                 val publicExponent: BigInteger =
                     ASN1Integer.getInstance(seq.getObjectAt(1)).getValue()
                 val keySpec = RSAPublicKeySpec(modulus, publicExponent)
                 val keyFactory = KeyFactory.getInstance("RSA")
                 keyFactory.generatePublic(keySpec)
             }
         }
     }
}