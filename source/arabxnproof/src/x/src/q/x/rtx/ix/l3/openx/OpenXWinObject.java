package q.x.rtx.ix.openx;

import org.apache.commons.codec.binary.Hex;
import q.x.rtx.format.text.json.openrtb.v25.WinObject;
import javax.crypto.spec.SecretKeySpec;

public class OpenXWinObject extends WinObject {
	private static SecretKeySpec integrity;
	private static SecretKeySpec encryption;
	private static final SsRtbCrypter crypter = new SsRtbCrypter();
	public OpenXWinObject(String hash, String cost, String lat,
                          String lon, String adId, String crid, String pubId, String image,
                          String forward, String price, String adm, String adtype, String domain, String bidType) {
		this.hash = hash;
		this.cost = cost;
		this.lat = lat;
		this.lon = lon;
		this.adId = adId;
		this.cridId = crid;
		this.pubId = pubId;
		this.image = image;
		this.forward = forward;
		this.adtype = adtype;
		this.timestamp = System.currentTimeMillis();
		this.domain = domain;
		this.bidtype = bidType;
		try {
			Double value = decrypt(price);
			value /= 1000;
			this.price = value.toString();
		} catch (Exception e) {
			this.price = price;
			e.printStackTrace();
		}
		this.adm = null;
	}
	public static double decrypt(String cypher) throws Exception{return crypter.decodeDecrypt(cypher, encryption, integrity);}
	public static SecretKeySpec getKeySpec(String keyStr) throws Exception {
		byte[] keyBytes = null;
		if (keyStr.length() == 44) {
			keyBytes = org.apache.commons.codec.binary.Base64.decodeBase64(keyStr.getBytes("US-ASCII"));
		} else if (keyStr.length() == 64) {
			keyBytes = Hex.decodeHex(keyStr.toCharArray());
		}
		return new SecretKeySpec(keyBytes, "HmacSHA1");
	}
	public static void setKeys(String ekey, String ikey) throws Exception {
		encryption = getKeySpec(ekey);
		integrity  = getKeySpec(ikey);
	}
}
