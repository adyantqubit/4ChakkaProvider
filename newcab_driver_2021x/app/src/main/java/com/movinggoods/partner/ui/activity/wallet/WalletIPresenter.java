package com.movinggoods.partner.ui.activity.wallet;

import com.movinggoods.partner.base.MvpPresenter;

import java.util.HashMap;

public interface WalletIPresenter<V extends WalletIView> extends MvpPresenter<V> {

    void getWalletData();
    void addMoney(HashMap<String, Object> obj);
    void getTrip(HashMap<String, Object> params);
//    void createOrder(HashMap<String, Object> obj);

}
