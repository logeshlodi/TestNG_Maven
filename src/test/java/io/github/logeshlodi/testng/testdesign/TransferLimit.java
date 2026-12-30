package io.github.logeshlodi.testng.testdesign;

/**
 * A UPI-style transfer limit, in paise: at least 1.00 and at most 1,00,000.00 per transfer, and at
 * most 2,00,000.00 per day including this transfer.
 */
public final class TransferLimit {

	public enum Result { OK, BELOW_MINIMUM, ABOVE_MAXIMUM, DAILY_LIMIT_REACHED }

	public static final long MINIMUM = 1_00;
	public static final long MAXIMUM = 1_00_000_00;
	public static final long DAILY = 2_00_000_00;

	private TransferLimit() {
	}

	public static Result check(long amountPaise, long alreadySentTodayPaise) {
		if (amountPaise < MINIMUM) {
			return Result.BELOW_MINIMUM;
		}
		if (amountPaise > MAXIMUM) {
			return Result.ABOVE_MAXIMUM;
		}
		if (alreadySentTodayPaise + amountPaise > DAILY) {
			return Result.DAILY_LIMIT_REACHED;
		}
		return Result.OK;
	}
}
