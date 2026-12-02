package com.example.incident.Service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import org.springframework.mail.javamail.JavaMailSender;

import javax.mail.Session;
import javax.mail.internet.MimeMessage;
import java.util.Optional;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class EmailNotificationServiceTest {

    @Test
    void redirigeVersAdresseTestQuandMatriculeAbsentDeLAnnuaire() throws Exception {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        StaticListableBeanFactory beanFactory = new StaticListableBeanFactory();
        beanFactory.addBean("mailSender", mailSender);
        MimeMessage message = new MimeMessage(Session.getInstance(new Properties()));
        AnnuaireService annuaireService = mock(AnnuaireService.class);
        when(annuaireService.trouverMail("211488")).thenReturn(Optional.empty());
        when(mailSender.createMimeMessage()).thenReturn(message);

        EmailNotificationService service = new EmailNotificationService(
                beanFactory.getBeanProvider(JavaMailSender.class), annuaireService,
                false, "no-reply@example.test",
                "Incidents", "test@example.test");

        service.notifierAgent("211488", "Incident déclaré", "Test");

        verify(mailSender).send(message);
        assertEquals("test@example.test", message.getRecipients(MimeMessage.RecipientType.TO)[0].toString());
        assertEquals("[TEST -> aucune adresse annuaire pour 211488] Incident déclaré", message.getSubject());
    }

    @Test
    void neEnvoiePasSiMatriculeAbsentEtPasDAdresseTest() {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        StaticListableBeanFactory beanFactory = new StaticListableBeanFactory();
        beanFactory.addBean("mailSender", mailSender);
        AnnuaireService annuaireService = mock(AnnuaireService.class);
        when(annuaireService.trouverMail("211488")).thenReturn(Optional.empty());

        EmailNotificationService service = new EmailNotificationService(
                beanFactory.getBeanProvider(JavaMailSender.class), annuaireService,
                false, "no-reply@example.test",
                "Incidents", "");

        service.notifierAgent("211488", "Incident déclaré", "Test");

        verifyNoInteractions(mailSender);
    }
}
