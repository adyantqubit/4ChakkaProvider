package com.movinggoods.partner.ui.activity.wallet;

import com.movinggoods.partner.base.MvpView;
import com.movinggoods.partner.data.network.model.TripResponse;
import com.movinggoods.partner.data.network.model.WalletMoneyAddedResponse;
import com.movinggoods.partner.data.network.model.WalletResponse;

public interface WalletIView extends MvpView {

    void onSuccess(WalletResponse response);

    void onSuccess(WalletMoneyAddedResponse response);

    void onError(Throwable e);

    void onSuccess(TripResponse tripResponse);

//    void onSuccess(Object orderResponse);

}
