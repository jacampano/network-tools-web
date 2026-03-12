package com.example.nettools.controller;

import com.example.nettools.model.ClientType;
import com.example.nettools.model.ClientTestResult;
import com.example.nettools.model.CommandRequest;
import com.example.nettools.model.CommandResult;
import com.example.nettools.model.DatabaseClientRequest;
import com.example.nettools.model.DatabaseType;
import com.example.nettools.model.LdapClientRequest;
import com.example.nettools.model.MailClientRequest;
import com.example.nettools.model.ToolType;
import com.example.nettools.service.ClientTestService;
import com.example.nettools.service.NetworkCommandService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class WebController {

    private static final Logger log = LoggerFactory.getLogger(WebController.class);

    private final NetworkCommandService commandService;
    private final ClientTestService clientTestService;

    public WebController(NetworkCommandService commandService, ClientTestService clientTestService) {
        this.commandService = commandService;
        this.clientTestService = clientTestService;
    }

    @ModelAttribute("tools")
    public ToolType[] tools() {
        return ToolType.values();
    }

    @ModelAttribute("clientTypes")
    public ClientType[] clientTypes() {
        return ClientType.values();
    }

    @ModelAttribute("databaseTypes")
    public DatabaseType[] databaseTypes() {
        return DatabaseType.values();
    }

    @ModelAttribute("request")
    public CommandRequest defaultRequest() {
        CommandRequest request = new CommandRequest();
        request.setTool(ToolType.PING);
        request.setCount(4);
        request.setTracerouteMaxHops(20);
        request.setTracerouteTimeoutSeconds(3);
        return request;
    }

    @ModelAttribute("ldapRequest")
    public LdapClientRequest defaultLdapRequest() {
        return new LdapClientRequest();
    }

    @ModelAttribute("mailRequest")
    public MailClientRequest defaultMailRequest() {
        return new MailClientRequest();
    }

    @ModelAttribute("databaseRequest")
    public DatabaseClientRequest defaultDatabaseRequest() {
        DatabaseClientRequest request = new DatabaseClientRequest();
        request.setDatabaseType(DatabaseType.POSTGRES);
        request.setPort(5432);
        return request;
    }

    @GetMapping("/")
    public String index(Model model) {
        log.info("Renderizando pagina principal de diagnostico");
        model.addAttribute("activeTab", "network-tools-console");
        model.addAttribute("activeClient", "LDAP");
        model.addAttribute("activeDbType", "POSTGRES");
        return "index";
    }

    @PostMapping("/run")
    public String run(
        @Valid @ModelAttribute("request") CommandRequest request,
        BindingResult bindingResult,
        Model model
    ) {
        log.info("Solicitud de diagnostico de red recibida: tool={}, target={}", request.getTool(), request.getTarget());
        model.addAttribute("activeTab", "network-tools-console");
        model.addAttribute("activeClient", "LDAP");
        model.addAttribute("activeDbType", "POSTGRES");

        if (bindingResult.hasErrors()) {
            log.warn("Solicitud de diagnostico de red con errores de validacion: {}", bindingResult.getErrorCount());
            model.addAttribute("result", new CommandResult("N/A", -1, "Formulario invalido. Revisa los campos marcados.", false));
            return "index";
        }

        try {
            CommandResult result = commandService.execute(request);
            log.info("Diagnostico de red completado: tool={}, exitCode={}, timeout={}",
                request.getTool(), result.exitCode(), result.timeout());
            model.addAttribute("result", result);
        } catch (IllegalArgumentException ex) {
            log.warn("Diagnostico de red rechazado por validacion de negocio: {}", ex.getMessage());
            bindingResult.reject("request.invalid", ex.getMessage());
            model.addAttribute("result", new CommandResult("N/A", -1, ex.getMessage(), false));
        }

        return "index";
    }

    @PostMapping("/clients/ldap")
    public String runLdap(
        @Valid @ModelAttribute("ldapRequest") LdapClientRequest ldapRequest,
        BindingResult bindingResult,
        Model model
    ) {
        log.info("Solicitud de prueba LDAP: host={}, port={}, ssl={}, startTls={}",
            ldapRequest.getHost(), ldapRequest.getPort(), ldapRequest.isSslEnabled(), ldapRequest.isStartTlsEnabled());
        model.addAttribute("activeTab", "clients");
        model.addAttribute("activeClient", "LDAP");
        model.addAttribute("activeDbType", "POSTGRES");

        if (bindingResult.hasErrors()) {
            log.warn("Solicitud LDAP con errores de validacion: {}", bindingResult.getErrorCount());
            return "index";
        }

        try {
            ClientTestResult clientResult = clientTestService.testLdap(ldapRequest);
            log.info("Prueba LDAP finalizada: success={}", clientResult.success());
            model.addAttribute("clientResult", clientResult);
        } catch (IllegalArgumentException ex) {
            log.warn("Prueba LDAP rechazada por validacion de negocio: {}", ex.getMessage());
            bindingResult.reject("ldap.invalid", ex.getMessage());
        }

        return "index";
    }

    @PostMapping("/clients/mail")
    public String runMail(
        @Valid @ModelAttribute("mailRequest") MailClientRequest mailRequest,
        BindingResult bindingResult,
        Model model
    ) {
        log.info("Solicitud de prueba SMTP: host={}, port={}, ssl={}, startTls={}, auth={}",
            mailRequest.getHost(), mailRequest.getPort(), mailRequest.isSslEnabled(),
            mailRequest.isStartTlsEnabled(), mailRequest.getUsername() != null && !mailRequest.getUsername().isBlank());
        model.addAttribute("activeTab", "clients");
        model.addAttribute("activeClient", "MAIL");
        model.addAttribute("activeDbType", "POSTGRES");

        if (bindingResult.hasErrors()) {
            log.warn("Solicitud SMTP con errores de validacion: {}", bindingResult.getErrorCount());
            return "index";
        }

        try {
            ClientTestResult clientResult = clientTestService.testMail(mailRequest);
            log.info("Prueba SMTP finalizada: success={}", clientResult.success());
            model.addAttribute("clientResult", clientResult);
        } catch (IllegalArgumentException ex) {
            log.warn("Prueba SMTP rechazada por validacion de negocio: {}", ex.getMessage());
            bindingResult.reject("mail.invalid", ex.getMessage());
        }

        return "index";
    }

    @PostMapping("/clients/database")
    public String runDatabase(
        @Valid @ModelAttribute("databaseRequest") DatabaseClientRequest databaseRequest,
        BindingResult bindingResult,
        Model model
    ) {
        String dbType = databaseRequest.getDatabaseType() != null
            ? databaseRequest.getDatabaseType().name()
            : "POSTGRES";

        log.info("Solicitud de prueba BBDD: type={}, host={}, port={}, ssl={}",
            dbType, databaseRequest.getHost(), databaseRequest.getPort(), databaseRequest.isSslEnabled());
        model.addAttribute("activeTab", "clients");
        model.addAttribute("activeClient", "DATABASE");
        model.addAttribute("activeDbType", dbType);

        if (bindingResult.hasErrors()) {
            log.warn("Solicitud BBDD con errores de validacion: {}", bindingResult.getErrorCount());
            return "index";
        }

        try {
            ClientTestResult clientResult = clientTestService.testDatabase(databaseRequest);
            log.info("Prueba BBDD finalizada: type={}, success={}", dbType, clientResult.success());
            model.addAttribute("clientResult", clientResult);
        } catch (IllegalArgumentException ex) {
            log.warn("Prueba BBDD rechazada por validacion de negocio: {}", ex.getMessage());
            bindingResult.reject("database.invalid", ex.getMessage());
        }

        return "index";
    }
}
