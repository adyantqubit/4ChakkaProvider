package com.movinggoods.partner.ui.activity.invite_friend;

import com.movinggoods.partner.base.MvpView;
import com.movinggoods.partner.data.network.model.UserResponse;

public interface InviteFriendIView extends MvpView {

    void onSuccess(UserResponse response);
    void onError(Throwable e);

}
