package com.movinggoods.partner.ui.activity.add_card;

import com.movinggoods.partner.base.MvpView;

public interface AddCardIView extends MvpView {

    void onSuccess(Object card);

    void onError(Throwable e);
}
