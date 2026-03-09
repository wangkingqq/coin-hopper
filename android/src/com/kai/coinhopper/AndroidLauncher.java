package com.kai.coinhopper;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;
import io.github.arnabmaji19.coinman.CoinMan;
import io.github.arnabmaji19.coinman.TipHandler;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

public class AndroidLauncher extends AndroidApplication implements TipHandler {
	private static final String TIP_RECEIVER_ADDRESS = "54JycxrvhipKsdY9HyCPbDVzpz8YozdwvA4DoSW4cEjy";
	private static final String TIP_AMOUNT_SOL = "0.1";

	@Override
	protected void onCreate (Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		AndroidApplicationConfiguration config = new AndroidApplicationConfiguration();
		initialize(new CoinMan(this), config);
	}

	@Override
	public void onTipRequested() {
		runOnUiThread(this::openWalletForTip);
	}

	private void openWalletForTip() {
		Intent solanaPayIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(buildSolanaPayUri()));
		if (tryOpenIntent(solanaPayIntent)) {
			return;
		}

		// Fallback for wallets that support Phantom universal transfer links.
		Intent phantomIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(buildPhantomTransferUri()));
		if (tryOpenIntent(phantomIntent)) {
			return;
		}

		Toast.makeText(
				this,
				"No Solana wallet found. Install a wallet app to tip.",
				Toast.LENGTH_LONG
		).show();
	}

	private boolean tryOpenIntent(Intent intent) {
		try {
			startActivity(intent);
			return true;
		} catch (ActivityNotFoundException ignored) {
			return false;
		}
	}

	private String buildSolanaPayUri() {
		return "solana:" + TIP_RECEIVER_ADDRESS
				+ "?amount=" + TIP_AMOUNT_SOL
				+ "&label=" + urlEncode("CoinHopper Tip")
				+ "&message=" + urlEncode("Thanks for playing CoinHopper!");
	}

	private String buildPhantomTransferUri() {
		return "https://phantom.app/ul/v1/transfer"
				+ "?address=" + TIP_RECEIVER_ADDRESS
				+ "&amount=" + TIP_AMOUNT_SOL;
	}

	private String urlEncode(String value) {
		try {
			return URLEncoder.encode(value, "UTF-8").replace("+", "%20");
		} catch (UnsupportedEncodingException ignored) {
			return value;
		}
	}
}
