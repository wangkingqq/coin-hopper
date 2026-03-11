package io.github.arnabmaji19.coinman;

public interface TipHandler {
    boolean isWalletConnected();

    void onWalletConnectRequested();

    void onTipRequested();
}
