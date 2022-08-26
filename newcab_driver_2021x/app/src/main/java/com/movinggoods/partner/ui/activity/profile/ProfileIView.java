package com.movinggoods.partner.ui.activity.profile;

import com.movinggoods.partner.base.MvpView;
import com.movinggoods.partner.data.network.model.TripResponse;
import com.movinggoods.partner.data.network.model.UserResponse;

public interface ProfileIView extends MvpView {

    void onSuccess(UserResponse user);

    void onSuccessUpdate(UserResponse object);

    void onError(Throwable e);

    void onSuccessPhoneNumber(Object object);

    void onVerifyPhoneNumberError(Throwable e);
    void onSuccess(TripResponse tripResponse);
}
