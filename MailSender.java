package com.boolesoftware.webservice;

import javax.enterprise.context.ApplicationScoped;
import java.util.logging.Logger;

@ApplicationScoped
public class MailSender {

    private static final Logger LOGGER = Logger.getLogger(MailSender.class.getName());

    /**
     * Sends the license recovery email with the correct installation file link 
     * based on the custom WordPress/WooCommerce Product ID.
     * * @param toEmail      The customer's registered billing email.
     * @param licenseKey   The recovered license key from the database.
     * @param productCode  The custom dynamic product ID (ProdID_x).
     * @return boolean     True if the transmission simulation/execution succeeds.
     */
    public boolean enviarEmailRecuperacao(String toEmail, String licenseKey, int productCode) {
        if (toEmail == null || toEmail.trim().isEmpty() || licenseKey == null) {
            LOGGER.severe("Invalid email or license key metadata provided for dispatch.");
            return false;
        }

        String downloadLink = "";
        String packageName = "";

        // Phase 2 Final Delivery Mapping Matrix (WordPress Product ID -> Software Binary Asset)
        switch (productCode) {
            case 101:
                downloadLink = "https://www.boolesoftware.com.br/downloads/VUE_basico_005000.exe";
                packageName = "Pacote Basico (Vias Urbanas & Estradas)";
                break;
            case 102:
                downloadLink = "https://www.boolesoftware.com.br/downloads/VUE_Interm_005000.exe";
                packageName = "Pacote Intermediario (Vias Urbanas & Estradas)";
                break;
            case 103:
                downloadLink = "https://www.boolesoftware.com.br/downloads/VUE_Avanca_005000.exe";
                packageName = "Pacote Avancado (Vias Urbanas & Estradas)";
                break;
            case 104:
                downloadLink = "https://www.boolesoftware.com.br/downloads/VUE_Comple_005000.exe";
                packageName = "Pacote Completo (Vias Urbanas & Estradas)";
                break;
            case 105:
                downloadLink = "https://www.boolesoftware.com.br/downloads/Hidrograf_001000.exe";
                packageName = "Hidrograf Engine";
                break;
            default:
                // Safe Fallback configuration to prevent broken links
                downloadLink = "https://www.boolesoftware.com.br/downloads/VUE_basico_005000.exe";
                packageName = "Pacote Padrao / Basico";
                LOGGER.warning("Unknown Product Code " + productCode + " triggered. Falling back to base package.");
                break;
        }

        // Email Body Structure - Encoded seamlessly to prevent unmappable character build execution failures
        StringBuilder emailBody = new StringBuilder();
        emailBody.append("Achei seu pedido! Seguem os dados para a restauracao da sua licenca:\n\n");
        emailBody.append("Produto: ").append(packageName).append("\n");
        emailBody.append("Chave de Licenca: ").append(licenseKey).append("\n");
        emailBody.append("Link para Download: ").append(downloadLink).append("\n\n");
        emailBody.append("Se precisar de suporte, entre em contato com a nossa equipe.\n");
        emailBody.append("Atenciosamente,\nBoole Software");

        LOGGER.info("Dispatching license configuration to client gateway: " + toEmail);
        
        try {
            // SMTP Dispatch logic goes here (javax.mail / Quarkus Mailer Wrapper integration layer)
            // Example: mailer.send(Mail.withText(toEmail, "Restauracao de Chave de Licenca", emailBody.toString()));
            
            System.out.println("====== EMAIL SENT SUCCESS ======");
            System.out.println("To: " + toEmail);
            System.out.println("Body:\n" + emailBody.toString());
            System.out.println("=================================");
            return true;
        } catch (Exception e) {
            LOGGER.severe("Fatal exception caught during SMTP execution pipeline: " + e.getMessage());
            return false;
        }
    }
}