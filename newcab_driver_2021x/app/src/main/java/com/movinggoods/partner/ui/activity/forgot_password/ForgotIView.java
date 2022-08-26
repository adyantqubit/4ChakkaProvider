package com.movinggoods.partner.ui.activity.forgot_password;

import com.movinggoods.partner.base.MvpView;
import com.movinggoods.partner.data.network.model.ForgotResponse;

public interface ForgotIView extends MvpView {

    void onSuccess(ForgotResponse forgotResponse);
    void onError(Throwable e);
}
