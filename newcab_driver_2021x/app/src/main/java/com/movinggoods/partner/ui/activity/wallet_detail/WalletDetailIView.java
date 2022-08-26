package com.movinggoods.partner.ui.activity.wallet_detail;

import com.movinggoods.partner.base.MvpView;
import com.movinggoods.partner.data.network.model.Transaction;

import java.util.ArrayList;

public interface WalletDetailIView extends MvpView {
    void setAdapter(ArrayList<Transaction> myList);
}
