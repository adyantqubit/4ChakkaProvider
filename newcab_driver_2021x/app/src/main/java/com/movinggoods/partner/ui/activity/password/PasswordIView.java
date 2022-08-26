package com.movinggoods.partner.ui.activity.password;

import com.movinggoods.partner.base.MvpView;
import com.movinggoods.partner.data.network.model.ForgotResponse;
import com.movinggoods.partner.data.network.model.User;

public interface PasswordIView extends MvpView {

    void onSuccess(ForgotResponse forgotResponse);

    void onSuccess(User object);

    void onError(Throwable e);
}
