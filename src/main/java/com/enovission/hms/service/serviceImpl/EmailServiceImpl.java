package com.enovission.hms.service.serviceImpl;

import com.enovission.hms.dto.EmailDTO;
import com.enovission.hms.service.EmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailServiceImpl implements EmailService {
    private final  JavaMailSender javaMailSender;

    public EmailServiceImpl(JavaMailSender javaMailSender) {
        this.javaMailSender = javaMailSender;
    }

    @Value("${spring.mail.username}")
    private String senderEmail;

    @Override
    public void sendEmailAlert(EmailDTO emailDTO) {
        try{
            SimpleMailMessage mailMessage = new SimpleMailMessage();
            mailMessage.setFrom(senderEmail);
            mailMessage.setTo(emailDTO.getRecipient());
            mailMessage.setText(emailDTO.getMessageBody());
            mailMessage.setSubject(emailDTO.getSubject());

            javaMailSender.send(mailMessage);
            System.out.println("Mail sent successfully");
        }catch (MailException e){
            throw new RuntimeException(e);
        }
    }


}
