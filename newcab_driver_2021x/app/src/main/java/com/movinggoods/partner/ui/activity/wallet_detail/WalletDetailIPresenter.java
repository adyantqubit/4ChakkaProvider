package com.movinggoods.partner.ui.activity.wallet_detail;

import com.movinggoods.partner.base.MvpPresenter;
import com.movinggoods.partner.data.network.model.Transaction;

import java.util.ArrayList;

public interface WalletDetailIPresenter<V extends WalletDetailIView> extends MvpPresenter<V> {
    void setAdapter(ArrayList<Transaction> myList);
}
