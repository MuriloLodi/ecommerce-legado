package br.edu.utfpr.ecommerce.email;

import br.edu.utfpr.ecommerce.comum.Email;
import br.edu.utfpr.ecommerce.comum.Filas;
import br.edu.utfpr.ecommerce.comum.Mensageria;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EmailServiceApp {

    private static final Logger LOG = LoggerFactory.getLogger(EmailServiceApp.class);

    public static void main(String[] args) {
        Mensageria mensageria = new Mensageria("email-service");

        mensageria.consumir(Filas.EMAIL, Email.class, email ->
                LOG.info("E-MAIL para {} | {} | {}", email.para(), email.assunto(), email.corpo()));
    }
}
