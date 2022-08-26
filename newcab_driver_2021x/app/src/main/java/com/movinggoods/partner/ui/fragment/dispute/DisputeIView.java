package com.movinggoods.partner.ui.fragment.dispute;

import com.movinggoods.partner.base.MvpView;
import com.movinggoods.partner.data.network.model.DisputeResponse;

import java.util.List;

public interface DisputeIView extends MvpView {

    void onSuccessDispute(List<DisputeResponse> responseList);

    void onSuccess(Object object);

    void onError(Throwable e);
}
