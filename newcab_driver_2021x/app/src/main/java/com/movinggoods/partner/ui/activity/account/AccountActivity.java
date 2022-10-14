package com.movinggoods.partner.ui.activity.account;
/**
 * Created by Ashish on 02-10-2022
 * Issue No - Chakka-129
 * Reason - Payment gateway integration
 */

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.JsonObject;
import com.movinggoods.partner.R;
import com.movinggoods.partner.base.BaseActivity;
import com.movinggoods.partner.common.Constants;
import com.movinggoods.partner.common.SharedHelper;
import com.movinggoods.partner.data.network.model.AccountResponse;
import com.movinggoods.partner.ui.activity.main.MainActivity;
import com.movinggoods.partner.ui.activity.regsiter.RegisterPresenter;

import java.util.HashMap;
import java.util.Map;

import butterknife.BindView;
import butterknife.ButterKnife;
import es.dmoral.toasty.Toasty;
import okhttp3.RequestBody;

public class AccountActivity extends BaseActivity implements AccountIView {

    String TAG = "AccountActivity";

    @BindView(R.id.address)
    EditText accountHolderAddress;
    @BindView(R.id.account_number)
    EditText accountNumber;
    @BindView(R.id.ifsc_code)
    EditText ifscCode;
    @BindView(R.id.add_account)
    Button addAccount;
    @BindView(R.id.withdrawAmt)
    EditText withdrawAmt;

    @BindView(R.id.acc_title)
    TextView acc_title;

    AccountPresenter presenter =new AccountPresenter();;

    @Override
    public int getLayoutId() {
        return R.layout.activity_account;
    }

    @Override
    public void initView() {
        ButterKnife.bind(this);
        presenter.attachView(this);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Account");
        showLoading();
        presenter.getAccount();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ButterKnife.bind(this);
        //setContentView(R.layout.activity_account);

        addAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (addAccount.getText().toString().equals("ADD ACCOUNT")) {
                    if (validate()) {
                        String accHolderAddress = accountHolderAddress.getText().toString();
                        String accNumber = accountNumber.getText().toString();
                        String ifscno = ifscCode.getText().toString();
                        Map<String, String> map = new HashMap<>();
                        map.put("account_holder_address", accHolderAddress);
                        map.put("account_number", accNumber);
                        map.put("ifsc_code", ifscno);
                        showLoading();
                        presenter.addAccount(map);
                    }
                }
                else{
                    if(withdrawAmt.getText().toString().trim().equals("")){
                        Toasty.error(AccountActivity.this, "Please enter withdraw amount", Toast.LENGTH_SHORT).show();
                    }
                    else if(Integer.parseInt(withdrawAmt.getText().toString())==0){
                        Toasty.error(AccountActivity.this, "Please enter valid amount", Toast.LENGTH_SHORT).show();
                    }
                    else{
                        Map<String, String> map = new HashMap<>();
                        map.put("withdraw_amount", withdrawAmt.getText().toString().trim());
                        showLoading();
                        presenter.withdrawAmount(map);
                    }
                }
            }
        });

//        withdrawBtn.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                if(withdrawAmt.getText().toString().trim().equals("")){
//                    Toast.makeText(AccountActivity.this, "Please enter withdraw amount", Toast.LENGTH_SHORT).show();
//                }else{
//                    Map<String, RequestBody> map = new HashMap<>();
//                    map.put("withdraw_amount", toRequestBody(withdrawAmt.getText().toString().trim()));
//                    showLoading();
//                    presenter.withdrawAmount(map);
//                }
//            }
//        });
    }

    @Override
    public void onAddAccountSuccess(AccountResponse account) {
        //if account is save successfully then show success msg and start main activity
        hideLoading();
        AlertDialog.Builder builder=new AlertDialog.Builder(AccountActivity.this);
        builder.setMessage(""+getString(R.string.account_added))
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        startActivity(new Intent(AccountActivity.this, MainActivity.class));
                        finish();
                    }
                });
        AlertDialog alert=builder.create();
        alert.show();
        //Toasty.success(this,getString(R.string.account_added)).show();


    }

    @Override
    public void onSuccess(Object object) {

        AccountResponse account= (AccountResponse) object;
        hideLoading();
        //Toast.makeText(this, "onSuccess "+account, Toast.LENGTH_LONG).show();
        //if provider account retrived then set data on UI and disable add account button
        if(account.getAccountNumber()!=null){
            acc_title.setText("Your Account Details");
            if(account.getStatus().equals("pending")){
                Toasty.info(this,"Please wait for account approval",Toast.LENGTH_LONG).show();
                accountHolderAddress.setText(account.getAccountHolderAddress());
                accountNumber.setText(account.getAccountNumber());
                ifscCode.setText(account.getIfscCode());
                accountHolderAddress.setEnabled(false);
                accountNumber.setEnabled(false);
                ifscCode.setEnabled(false);
                withdrawAmt.setVisibility(View.INVISIBLE);
                addAccount.setText("WITHDRAW");
                addAccount.setVisibility(View.INVISIBLE);
            }else {
                accountHolderAddress.setText(account.getAccountHolderAddress());
                accountNumber.setText(account.getAccountNumber());
                ifscCode.setText(account.getIfscCode());
                accountHolderAddress.setEnabled(false);
                accountNumber.setEnabled(false);
                ifscCode.setEnabled(false);
                withdrawAmt.setVisibility(View.VISIBLE);
                addAccount.setText("WITHDRAW");
                addAccount.setVisibility(View.VISIBLE);
                //addAccount.setEnabled(false);
                //withdrawBtn.setEnabled(true);
            }
        }else{
            AlertDialog.Builder builder=new AlertDialog.Builder(AccountActivity.this);

            builder.setMessage("To withdraw money from wallet you must provide your account details." +
                            " Do you want to add your account details?")
                    .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            accountHolderAddress.setEnabled(true);
                            accountNumber.setEnabled(true);
                            ifscCode.setEnabled(true);
                            //addAccount.setEnabled(true);
                            withdrawAmt.setVisibility(View.INVISIBLE);
                            addAccount.setText("ADD ACCOUNT");
                            //withdrawBtn.setEnabled(false);
                        }
                    })
                    .setNegativeButton("No",new DialogInterface.OnClickListener(){
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            Toasty.error(getApplicationContext(),"You can't withdraw money without " +
                                    "providing account details",Toast.LENGTH_LONG).show();
                            startActivity(new Intent(AccountActivity.this, MainActivity.class));
                            finish();
                        }
                    });
            AlertDialog alert=builder.create();
            alert.show();
        }
    }

    @Override
    public void onWithdrawSuccess(Object msg) {
        String message=msg.toString();
        hideLoading();
        if(message.equals("withdrawal amount more than wallet amount")) {
            Toasty.error(AccountActivity.this, "" + message, Toast.LENGTH_LONG).show();
        }
        else {

            AlertDialog.Builder builder=new AlertDialog.Builder(AccountActivity.this);
            builder.setMessage(""+message)
                    .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            startActivity(new Intent(AccountActivity.this, MainActivity.class));
                            finish();
                        }
                    });
            AlertDialog alert=builder.create();
            alert.show();
            //Toasty.success(AccountActivity.this, "" + message, Toast.LENGTH_LONG).show();
        }

    }

    private boolean validate() {
        //validate all data before sending it to backend

        if (accountHolderAddress.getText().toString().trim().isEmpty()) {
            accountHolderAddress.setError(getString(R.string.invalid_account_holder_address));
            accountHolderAddress.requestFocus();
            // Toasty.error(this, getString(R.string.invalid_first_name), Toast.LENGTH_SHORT, true).show();
            return false;
        }

        else  if(!accountHolderAddress.getText().toString().matches( ".*[a-z A-Z]+.*" )){
            accountHolderAddress.setError(getString(R.string.invalid_account_holder_address_structure2));
            accountHolderAddress.requestFocus();
            return false;
        }

  
        else if (accountNumber.getText().toString().trim().isEmpty()) {
            accountNumber.setError("Please enter account number");
            accountNumber.requestFocus();
            return false;
        }

        else if (accountNumber.getText().toString().length()>18) {
            accountNumber.setError("Please a valid account number");
            accountNumber.requestFocus();
            return false;
        }
        else if(!accountNumber.getText().toString().matches( "^[0-9]+$" )){
            accountNumber.setError("Only numeric digits are allowed on account number");
            accountNumber.requestFocus();
            return false;
        }
        if (ifscCode.getText().toString().trim().isEmpty()) {
            ifscCode.setError("Please enter IFSC code");
            ifscCode.requestFocus();
            return false;
        }
        else if (ifscCode.getText().toString().length()!=11) {
            ifscCode.setError("IFSC code must contain 11 characters");
            ifscCode.requestFocus();
            return false;
        }
        else if(!ifscCode.getText().toString().matches( "^[a-zA-Z0-9]+$" )){
            ifscCode.setError("Please provide a valid IFSC code");
            ifscCode.requestFocus();
            return false;

        }else  if(!ifscCode.getText().toString().matches( ".*[a-zA-Z]+.*" )){
            ifscCode.setError("IFSC code cannot be just numbers");
            ifscCode.requestFocus();
            return false;
        }
        else return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                onBackPressed();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }
    @Override
    public void onError(Object e){
        //hideLoading();
        Toasty.error(AccountActivity.this," jkkhkj"+e.toString(),Toast.LENGTH_LONG).show();
        startActivity(new Intent(AccountActivity.this, MainActivity.class));
        finish();
    }

}