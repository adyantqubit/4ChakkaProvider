package com.movinggoods.partner.ui.activity.email;

import com.google.gson.JsonObject;
import com.movinggoods.partner.base.MvpView;
import com.movinggoods.partner.data.network.model.ForgotResponse;
import com.movinggoods.partner.data.network.model.ForgotResponse1;
import com.movinggoods.partner.data.network.model.User;

public interface EmailIView extends MvpView {
    void onSuccess(User object);
   // void onSuccess(ForgotResponse forgotResponse);
    void onSuccess(ForgotResponse object);
    void onSuccess(ForgotResponse1 object1);
    void onError(Throwable e);
    /**
     * Added by- Ashish on 16-09-2022
     * Issue No- 4CH-E04
     * Reason- driver should get OTP on mobile number
     */
    void onPhoneSuccess(JsonObject msg);
    void onSuccess(User object);
    /**
     * End of code addition
     */
}
