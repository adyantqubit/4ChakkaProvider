package com.movinggoods.partner.ui.activity.document;

import com.movinggoods.partner.base.MvpView;
import com.movinggoods.partner.data.network.model.DriverDocumentResponse;

public interface DocumentIView extends MvpView {

    void onSuccess(DriverDocumentResponse response);

    void onDocumentSuccess(DriverDocumentResponse response);

    void onError(Throwable e);

    void onSuccessLogout(Object object);

}
