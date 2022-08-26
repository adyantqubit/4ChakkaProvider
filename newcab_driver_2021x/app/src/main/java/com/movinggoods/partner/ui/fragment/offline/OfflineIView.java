package com.movinggoods.partner.ui.fragment.offline;

import com.movinggoods.partner.base.MvpView;

public interface OfflineIView extends MvpView {

    void onSuccess(Object object);
    void onError(Throwable e);
}
