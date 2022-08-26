package com.movinggoods.partner.ui.activity.sociallogin;

import com.movinggoods.partner.base.MvpView;
import com.movinggoods.partner.data.network.model.Token;

public interface SocialLoginIView extends MvpView {

    void onSuccess(Token token);
    void onError(Throwable e);
}
