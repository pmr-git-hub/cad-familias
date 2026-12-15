package br.gov.pmr.cad_familias.service.auth;

import br.gov.pmr.cad_familias.domain.tecnico.Especialidade;
import br.gov.pmr.cad_familias.domain.tecnico.Tecnico;
import br.gov.pmr.cad_familias.domain.usuario.Perfil;
import br.gov.pmr.cad_familias.domain.usuario.Usuario;
import br.gov.pmr.cad_familias.repository.tecnico.TecnicoRepository;
import br.gov.pmr.cad_familias.repository.usuario.UsuarioRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;

/**
 * Cria o primeiro usuário ADMIN quando o sistema sobe com a tabela
 * {@code usuario} vazia, para a configuração inicial não depender de
 * inserção manual no banco.
 *
 * <p>Idempotente: se já existir qualquer usuário, não faz nada.</p>
 *
 * <p>As credenciais vêm de {@code app.admin-bootstrap.*}, ligadas às
 * variáveis de ambiente {@code APP_ADMIN_USERNAME},
 * {@code APP_ADMIN_PASSWORD}, {@code APP_ADMIN_NOME} e
 * {@code APP_ADMIN_CPF}. O padrão {@code admin}/{@code 123456} existe
 * somente no perfil {@code local} de desenvolvimento
 * ({@code application-local.yml}); fora dele, sem as variáveis
 * definidas, a subida falha com mensagem explicando o que falta, em vez
 * de criar um admin com senha conhecida num ambiente real — o
 * repositório é público e nenhuma senha padrão pode nascer em
 * homologação/produção.</p>
 *
 * <p>Depois do primeiro acesso, crie o usuário real, inative o admin de
 * bootstrap se for o caso e remova as variáveis de ambiente.</p>
 */
@Component
public class AdminBootstrapRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrapRunner.class);

    private final UsuarioRepository usuarioRepository;
    private final TecnicoRepository tecnicoRepository;
    private final PasswordEncoder passwordEncoder;
    private final Environment environment;

    @PersistenceContext
    private EntityManager entityManager;

    @Value("${app.admin-bootstrap.username:}")
    private String username;

    @Value("${app.admin-bootstrap.password:}")
    private String password;

    @Value("${app.admin-bootstrap.nome:Administrador}")
    private String nome;

    @Value("${app.admin-bootstrap.cpf:000.000.000-00}")
    private String cpf;

    public AdminBootstrapRunner(UsuarioRepository usuarioRepository,
                                TecnicoRepository tecnicoRepository,
                                PasswordEncoder passwordEncoder,
                                Environment environment) {
        this.usuarioRepository = usuarioRepository;
        this.tecnicoRepository = tecnicoRepository;
        this.passwordEncoder = passwordEncoder;
        this.environment = environment;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (usuarioRepository.count() > 0) {
            return;
        }

        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {
            throw new IllegalStateException(
                    "Nenhum usuário cadastrado e credenciais do admin inicial não "
                            + "configuradas. Defina APP_ADMIN_USERNAME e "
                            + "APP_ADMIN_PASSWORD (opcionalmente APP_ADMIN_NOME e "
                            + "APP_ADMIN_CPF) e suba a aplicação novamente. "
                            + "Senha padrão só existe no perfil local de desenvolvimento.");
        }

        boolean perfilLocal = Arrays.stream(environment.getActiveProfiles())
                .anyMatch(perfil -> perfil.equalsIgnoreCase("local")
                        || perfil.equalsIgnoreCase("dev")
                        || perfil.equalsIgnoreCase("development"));
        if (perfilLocal && "123456".equals(password)) {
            log.warn("Admin inicial criado com a senha padrão de desenvolvimento. "
                    + "Isso só é aceitável no ambiente local.");
        }

        Tecnico tecnico = tecnicoRepository.findByCpf(cpf).orElseGet(() -> {
            Tecnico novo = new Tecnico();
            novo.setNome(nome);
            novo.setCpf(cpf);
            novo.setEspecialidade(Especialidade.OUTRO);
            novo.setAtivo(true);
            // Sentinela do bootstrap: ainda não existe usuário para ser o autor.
            novo.setCriadoPor(0L);
            return tecnicoRepository.saveAndFlush(novo);
        });

        Usuario admin = new Usuario();
        admin.setTecnico(tecnico);
        admin.setUsername(username);
        admin.setPassword(passwordEncoder.encode(password));
        admin.setPerfil(Perfil.ADMIN);
        admin.setAtivo(true);
        admin = usuarioRepository.saveAndFlush(admin);

        // criado_por é updatable = false na entidade; o ajuste do sentinela
        // para o id real do usuário é feito direto no banco.
        entityManager.createNativeQuery(
                        "UPDATE tecnico SET criado_por = ?1 WHERE id = ?2 AND criado_por = 0")
                .setParameter(1, admin.getId())
                .setParameter(2, tecnico.getId())
                .executeUpdate();

        log.info("Usuário admin inicial '{}' criado (bootstrap de primeiro acesso). "
                + "Crie o usuário real, inative este se for o caso e remova as "
                + "variáveis APP_ADMIN_* do ambiente.", username);
    }
}
