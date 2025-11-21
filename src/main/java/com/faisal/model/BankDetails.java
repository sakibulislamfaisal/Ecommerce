package com.faisal.model;
import lombok.*;

@Data
public class BankDetails {
    private String accountNumber;
    private String accountHolderName;
    private String bankName;
    private String ifscCode;
}
