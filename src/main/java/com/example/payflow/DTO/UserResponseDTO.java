package com.example.payflow.DTO;
import lombok.Data;

@Data
public class UserResponseDTO {
        private String upiId;
        private String phoneNumber;
        private Double balance;

        public static class LoginRequest {

                private String upiId;
                private String pin;

                public String getUpiId() {
                    return upiId;
                }

                public void setUpiId(String upiId) {
                    this.upiId = upiId;
                }

                public String getPin() {
                    return pin;
                }

                public void setPin(String pin) {
                    this.pin = pin;
                }
        }
}
