package com.movinggoods.partner.ui.activity.wallet;

import com.google.gson.JsonObject;
import com.movinggoods.partner.base.MvpView;
import com.movinggoods.partner.data.network.model.TripResponse;
import com.movinggoods.partner.data.network.model.WalletMoneyAddedResponse;
import com.movinggoods.partner.data.network.model.WalletResponse;

public interface WalletIView extends MvpView {

    void onSuccess(WalletResponse response);

    void onSuccess(WalletMoneyAddedResponse response);

    void onError(Throwable e);

    void onSuccess(TripResponse tripResponse);
    /**
     * Added by Ashish on 25-09-2022
     * Issue No - Chakka-92
     * Reason - Payment gateway integration
     */
    void onCreateCashfreeOrderSuccess(JsonObject obj);
    /**
     * End of code addition
     */
//    void onSuccess(Object orderResponse);

}
