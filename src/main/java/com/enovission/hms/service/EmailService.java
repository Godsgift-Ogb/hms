package com.enovission.hms.service;

import com.enovission.hms.dto.EmailDTO;

public interface EmailService {
    void  sendEmailAlert(EmailDTO emailDTO);
}
