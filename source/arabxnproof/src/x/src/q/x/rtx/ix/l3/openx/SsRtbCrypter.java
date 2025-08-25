package q.x.rtx.ix.openx;

import org.apache.commons.codec.DecoderException;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.codec.binary.Hex;
import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Random;

public class SsRtbCrypter {
  private static final Charset US_ASCII = Charset.forName("US-ASCII");
  private static final String HMAC_SHA1 = "HmacSHA1";
  private static final int IV_SIZE = 16;
  private static final int CIPHERTEXT_SIZE = 8;
  private static final int INTEGRITY_SIZE = 4;
  private final Random rand;
  public SsRtbCrypter() {
    this.rand = new Random();
  }
  public SecretKey b64StrToKey(String b64Str) {
    byte[] keyBytes = Base64.decodeBase64(b64Str.getBytes(US_ASCII));
    return new SecretKeySpec(keyBytes, HMAC_SHA1);
  }
  public SecretKey hexStrToKey(String hexKey) throws DecoderException {
    char[] keyChars = hexKey.toCharArray();
    byte[] keyBytes = Hex.decodeHex(keyChars);
    return new SecretKeySpec(keyBytes, HMAC_SHA1);
  }
  public String encryptEncode(long value, String b64EncryptKey, String b64IntegrityKey) {
    return encryptEncode(value, b64StrToKey(b64EncryptKey), b64StrToKey(b64IntegrityKey));
  }
  public long decodeDecrypt(String base64Websafe, String b64EncryptKey, String b64IntegrityKey) throws SsRtbDecryptingException {
    return decodeDecrypt(base64Websafe, b64StrToKey(b64EncryptKey), b64StrToKey(b64IntegrityKey));
  }
  public String encryptEncode(long value, SecretKey encryptKey, SecretKey integrityKey) {
    byte[] encrypted = encrypt(toBytes(value), encryptKey, integrityKey);
    String b64NonWebsafe = new String(Base64.encodeBase64(encrypted), US_ASCII);
    String b64Websafe = b64NonWebsafe.replace("+", "-").replace("/", "_");
    return b64Websafe.substring(0, 38);
  }
  public long decodeDecrypt(String base64Websafe, SecretKey encryptKey, SecretKey integrityKey) throws SsRtbDecryptingException {
    String base64NonWebsafe = base64Websafe.replace("-", "+").replace("_", "/") + "==";
    byte[] encrypted = Base64.decodeBase64(base64NonWebsafe.getBytes(US_ASCII));
    byte[] decrypted = decrypt(encrypted, encryptKey, integrityKey);
    return toLong(decrypted);
  }
  public byte[] encrypt(byte[] unciphered, String b64EncryptKey, String b64IntegrityKey) {
    return encrypt(unciphered, b64StrToKey(b64EncryptKey), b64StrToKey(b64IntegrityKey));
  }
  public byte[] decrypt(byte[] ciphered, String b64EncryptKey, String b64IntegrityKey) throws SsRtbDecryptingException {
    return decrypt(ciphered, b64StrToKey(b64EncryptKey), b64StrToKey(b64IntegrityKey));
  }
  public byte[] encrypt(
      byte[] unciphered,
      SecretKey encryptionKey,
      SecretKey integrityKey) {
    byte[] out = new byte[IV_SIZE + CIPHERTEXT_SIZE + INTEGRITY_SIZE];
    ByteBuffer outBuff = ByteBuffer.wrap(out);
    outBuff.putLong(System.currentTimeMillis());
    outBuff.putLong(rand.nextLong());
    outBuff.flip();
    try {
      Mac mac = Mac.getInstance(HMAC_SHA1);
      mac.init(encryptionKey);
      mac.update(outBuff);
      outBuff.limit(IV_SIZE + CIPHERTEXT_SIZE + INTEGRITY_SIZE);
      outBuff.put(mac.doFinal(), 0, CIPHERTEXT_SIZE);
      for (int i = 0; i < CIPHERTEXT_SIZE; i++) {
        out[IV_SIZE + i] = (byte)(out[IV_SIZE + i] ^ unciphered[i]);
      }
      mac.init(integrityKey);
      mac.update(unciphered);
      mac.update(out, 0, 16);
      outBuff.put(mac.doFinal(), 0, INTEGRITY_SIZE);
      return out;
    } catch (NoSuchAlgorithmException e) {
      throw new RuntimeException("HmacSHA1 not supported.", e);
    } catch (InvalidKeyException e) {
      throw new RuntimeException("Key not valid for HmacSHA1", e);
    }
  }
public byte[] decrypt(byte[] crypted, SecretKey encryptionKey, SecretKey integrityKey)
      throws SsRtbDecryptingException {
    byte[] unciphered = new byte[CIPHERTEXT_SIZE];
    try {
      Mac mac = Mac.getInstance(HMAC_SHA1);
      mac.init(encryptionKey);
      mac.update(crypted, 0, IV_SIZE);
      byte[] pad = mac.doFinal();
      for (int i = 0; i < CIPHERTEXT_SIZE; i++) {
        unciphered[i] = (byte)(pad[i] ^ crypted[IV_SIZE + i]);
      }
      mac.init(integrityKey);
      mac.update(unciphered);
      mac.update(crypted, 0, IV_SIZE);
      byte[] signature = mac.doFinal();
      for (int i = 0; i < INTEGRITY_SIZE; i++) {
        if (signature[i] != crypted[IV_SIZE + CIPHERTEXT_SIZE + i]) {
          throw new SsRtbDecryptingException("Signature does not match.", null);
        }
      }
    } catch (NoSuchAlgorithmException e) {
      throw new RuntimeException("HmacSHA1 not supported.", e);
    } catch (InvalidKeyException e) {
      throw new RuntimeException("Key not valid for HmacSHA1", e);
    }
    return unciphered;
  }
  protected byte[] toBytes(long val) {
    byte[] buff = new byte[8];
    buff[0] = (byte)(val >>> 56);
    buff[1] = (byte)(val >>> 48);
    buff[2] = (byte)(val >>> 40);
    buff[3] = (byte)(val >>> 32);
    buff[4] = (byte)(val >>> 24);
    buff[5] = (byte)(val >>> 16);
    buff[6] = (byte)(val >>>  8);
    buff[7] = (byte)(val >>>  0);
    return buff;
  }
  protected long toLong(byte[] buff) {
    return (((long)buff[0] << 56) +
            ((long)(buff[1] & 255) << 48) +
            ((long)(buff[2] & 255) << 40) +
            ((long)(buff[3] & 255) << 32) +
            ((long)(buff[4] & 255) << 24) +
            ((buff[5] & 255) << 16) +
            ((buff[6] & 255) <<  8) +
            ((buff[7] & 255) <<  0));
  }
}
