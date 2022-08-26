package com.movinggoods.partner.ui.activity.email;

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
}
