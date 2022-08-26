package com.movinggoods.partner.ui.bottomsheetdialog.cancel;

import com.movinggoods.partner.base.MvpView;
import com.movinggoods.partner.data.network.model.CancelResponse;

import java.util.List;

public interface CancelDialogIView extends MvpView {

    void onSuccessCancel(Object object);
    void onError(Throwable e);
    void onSuccess(List<CancelResponse> response);
    void onReasonError(Throwable e);
}
