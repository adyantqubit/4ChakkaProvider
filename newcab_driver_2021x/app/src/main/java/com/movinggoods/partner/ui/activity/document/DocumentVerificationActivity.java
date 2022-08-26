/**
 * Created by- Ashish on 09-06-2022
 * Reason- This activity will be shown in place of DocumentActivity when a user has already uploaded a document.
 * Desc- It will show a screen indicating user that his documents are uploaded but hasn't verified yet.
 */

package com.movinggoods.partner.ui.activity.document;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;

import com.movinggoods.partner.R;

public class DocumentVerificationActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_document_not_verified);
    }
}