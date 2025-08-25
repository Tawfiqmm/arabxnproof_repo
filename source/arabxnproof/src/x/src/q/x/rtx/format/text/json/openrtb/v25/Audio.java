package q.x.rtx.format.text.json.openrtb.v25;

import java.util.ArrayList;
import java.util.List;
import q.x.rtx.conf.Creative;
import q.x.rtx.probe.Probe;

public class Audio {
	public int required = 0;
	public int minduration = -1;
	public int maxduration = -1;
	public int startdelay = -1;
	public int maxextended = -1;
	public int minbitrate = -1;
	public int maxbitrate = -1;
	public List<Integer> delivery;
	public List<Integer> api;
	public int maxseq = -1;
	public int feed = -1;
	public int stitched = -1;
	public int nvol = -1;
	public List<Integer> protocols = new ArrayList<>();
	public List<String> mimeTypes = new ArrayList<String>();
	public Audio(){}
	public boolean matched(Creative c, BidRequest br, String adId,  StringBuilder errorString, Probe probe) throws Exception {
		if (c.mime_type == null) {
			if (errorString != null){errorString.append("Mime type is not defined in creative");}
			probe.process(br.getExchange(),  adId, c.impid, Probe.AUDIO_MISSING_MIME);
			return false;
		}
		if (mimeTypes.contains(c.mime_type)==false) {
			if (errorString != null) {
				errorString.append("Mime type of impression does not match creative");
			}
			probe.process(br.getExchange(),  adId, c.impid, Probe.AUDIO_MIME_MISMATCH);
			return false;
		}
		if (minduration != -1) {
			if (c.audio_duration ==null) {
				if (errorString != null) {
					errorString.append("Duration of audio creative not specified but impresssion demands it");
				}
				probe.process(br.getExchange(),  adId, c.impid, Probe.AUDIO_MISSING_DURATION);
				return false;
			}
			if (c.audio_duration != null && c.audio_duration < minduration) {
				if (errorString != null) {
					errorString.append("Duration of audio creative is less than duration of impression");
				}
				probe.process(br.getExchange(),  adId, c.impid, Probe.AUDIO_MINDURATION_MISMATCH);
				return false;
			}
		}
		if (maxduration != -1) {
			if (c.audio_duration ==null) {
				if (errorString != null) {
					errorString.append("Duration of audio creative not specified but impression demands it");
				}
				probe.process(br.getExchange(),  adId, c.impid, Probe.AUDIO_MISSING_DURATION);
				return false;
			}
			if (c.audio_duration != null && c.audio_duration > maxduration) {
				if (errorString != null) {
					errorString.append("Duration of audio creative is greater than duration of impression");
				}
				probe.process(br.getExchange(),  adId, c.impid, Probe.AUDIO_MAXDURATION_MISMATCH);
				return false;
			}
		}
		if (protocols != null) {
			if (c.audio_protocol == null) {
				if (errorString != null) {
					errorString.append("Protocol of audio creative not specified but impression demands it");
				}
				probe.process(br.getExchange(),  adId, c.impid, Probe.AUDIO_MISSING_PROTOCOLS);
				return false;
			}
			if (protocols.contains(c.audio_protocol)==false) {
				if (errorString != null) {
					errorString.append("Protocol of audio creative not supported by impression");
				}
				probe.process(br.getExchange(),  adId, c.impid, Probe.AUDIO_PROTOCOLS_MISMATCH);
				return false;
			}
		}
		if (startdelay != -1) {
			if (c.audio_start_delay == null) {
				if (errorString != null) {
					errorString.append("Start delay specification required by audio impression but creative doesn't");
				}
				probe.process(br.getExchange(),  adId, c.impid, Probe.AUDIO_MISSING_STARTDELAY);
				return false;
			}
			if (c.audio_start_delay != null && c.audio_start_delay > startdelay) {
				if (errorString != null) {
					errorString.append("Start delay of creative > than what impression specified");
				}
				probe.process(br.getExchange(),  adId, c.impid, Probe.AUDIO_STARTDELAY_MISMATCH);
				return false;
			}
		}
		
		if (minbitrate != -1) {
			if (c.audio_bitrate == null) {
				if (errorString != null) {
					errorString.append("Impression requires a bitrate, but creative doesn't provide one.");
				}
				probe.process(br.getExchange(),  adId, c.impid, Probe.AUDIO_MISSING_BITRATE);
				return false;
			}
			if (c.audio_bitrate < minbitrate) {
				if (errorString != null) {
					errorString.append("Bitrate of creative is less than min bit rate of the impression");
				}
				probe.process(br.getExchange(),  adId, c.impid, Probe.AUDIO_BITRATE_TOO_SMALL);
				return false;
			}
		}
		
		if (maxbitrate != -1) {
			if (c.audio_bitrate == null) {
				if (errorString != null) {
					errorString.append("Impression requires a bitrate, but creative doesn't provide one.");
				}
				probe.process(br.getExchange(),  adId, c.impid, Probe.AUDIO_MISSING_BITRATE);
				return false;
			}
			if (c.audio_bitrate > maxbitrate) {
				if (errorString != null) {
					errorString.append("Bitrate of creative is greater than min bit rate of the impression");
				}
				probe.process(br.getExchange(),  adId, c.impid, Probe.AUDIO_BIRATE_TOO_LARGE);
				return false;
			}
		}
		return true;
	}
}
