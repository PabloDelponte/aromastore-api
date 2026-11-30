package com.aromastore.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.media.IntegerSchema;

import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.Map;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {

        return new OpenAPI()

                .info(new Info()
                        .title("AromaStore API")
                        .version("1.0.0")
                        .description("""
                            API REST multicanal para gerenciamento
                            comercial de velas aromáticas.

                            ## Funcionalidades
                            - Cadastro e autenticação de usuários.
                            - Gerenciamento de produtos e unidades.
                            - Controle de estoque e movimentações.
                            - Pedidos multicanal.
                            - Simulação de pagamentos.
                            - Baixa automática de estoque.
                            - Auditoria de operações.

                            ## Canais de atendimento
                            APP, TOTEM, BALCAO, PICKUP e WEB.

                            ## Segurança
                            Autenticação JWT com validade de 3600 segundos.

                            ADMIN: gerenciamento das operações comerciais.

                            CLIENTE: consulta de produtos e unidades.

                            ## Pagamentos
                            Integração simulada, sem transações financeiras reais.

                            ## Privacidade
                            Senhas protegidas com BCrypt.
                            Não são armazenados dados de cartões.
                            """)
                        .contact(new Contact()
                                .name("AromaStore - Projeto Acadêmico")
                                .url("https://github.com/PabloDelponte/aromastore-api")
                        )
                )

                .components(new Components()
                        .addSecuritySchemes(
                                "bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                        )
                )

                .addSecurityItem(
                        new SecurityRequirement()
                                .addList("bearerAuth")
                );
    }

    @Bean
    public OpenApiCustomizer documentacaoEndpoints() {

        return openApi -> {

            if (openApi.getPaths() == null) {
                return;
            }

            openApi.getPaths().forEach((rota, pathItem) -> {

                pathItem.readOperationsMap().forEach((metodo, operacao) -> {

                    String verbo = metodo.name();

                    boolean cadastro =
                            rota.equals("/api/auth/cadastro");

                    boolean login =
                            rota.equals("/api/auth/login");

                    boolean publico =
                            cadastro || login
                            || rota.equals("/api/health");

                    boolean consultaCliente =
                            verbo.equals("GET")
                            && (rota.startsWith("/api/produtos")
                            || rota.startsWith("/api/unidades"));

                    if (publico) {

                        operacao.setSecurity(new ArrayList<>());

                        operacao.setDescription(
                                "Endpoint público. Não exige token JWT."
                        );

                    } else {

                        operacao.setDescription(
                                consultaCliente
                                ? "Acesso permitido aos perfis ADMIN e CLIENTE."
                                : "Acesso restrito ao perfil ADMIN."
                        );

                        adicionarErro(
                                operacao,
                                "401",
                                "Token ausente, inválido ou expirado.",
                                "NAO_AUTENTICADO"
                        );

                        adicionarErro(
                                operacao,
                                "403",
                                "Usuário sem permissão para acessar o recurso.",
                                "ACESSO_NEGADO"
                        );
                    }

                    if (verbo.equals("POST")
                            || verbo.equals("PUT")
                            || verbo.equals("PATCH")) {

                        adicionarErro(
                                operacao,
                                "400",
                                "Dados inválidos ou requisição incorreta.",
                                "DADOS_INVALIDOS"
                        );
                    }

                    if (rota.contains("{")
                            || rota.equals("/api/pedidos")
                            || rota.equals("/api/pagamentos")
                            || rota.equals("/api/estoques")) {

                        adicionarErro(
                                operacao,
                                "404",
                                "Recurso relacionado não encontrado.",
                                "RECURSO_NAO_ENCONTRADO"
                        );
                    }

                    if (cadastro
                            || (!publico && !verbo.equals("GET"))) {

                        adicionarErro(
                                operacao,
                                "409",
                                "Conflito de dados ou regra de negócio.",
                                "CONFLITO_REGRA_NEGOCIO"
                        );
                    }

                    if (login) {

                        adicionarErro(
                                operacao,
                                "401",
                                "E-mail ou senha inválidos.",
                                "NAO_AUTENTICADO"
                        );
                    }

                    if (verbo.equals("POST")
                            && (cadastro
                            || rota.equals("/api/produtos")
                            || rota.equals("/api/unidades")
                            || rota.equals("/api/estoques")
                            || rota.equals("/api/pedidos")
                            || rota.equals("/api/pagamentos"))) {

                        if (operacao.getResponses().containsKey("200")) {

                            ApiResponse resposta =
                                    operacao.getResponses().remove("200");

                            resposta.setDescription(
                                    "Recurso criado com sucesso."
                            );

                            operacao.getResponses()
                                    .addApiResponse("201", resposta);
                        }
                    }

                    adicionarErro(
                            operacao,
                            "500",
                            "Erro interno do servidor.",
                            "ERRO_INTERNO"
                    );

                });
            });
        };
    }

    private void adicionarErro(
            Operation operacao,
            String status,
            String mensagem,
            String codigo) {

        ObjectSchema schema = new ObjectSchema();

        schema.addProperty(
                "timestamp",
                new StringSchema().format("date-time")
        );

        schema.addProperty(
                "status",
                new IntegerSchema()
        );

        schema.addProperty(
                "codigo",
                new StringSchema()
        );

        schema.addProperty(
                "mensagem",
                new StringSchema()
        );

        MediaType mediaType = new MediaType()
                .schema(schema)
                .example(Map.of(
                        "timestamp", "2026-11-30T12:00:00Z",
                        "status", Integer.parseInt(status),
                        "codigo", codigo,
                        "mensagem", mensagem
                ));

        ApiResponse resposta = new ApiResponse()
                .description(mensagem)
                .content(new Content()
                        .addMediaType(
                                "application/json",
                                mediaType
                        )
                );

        operacao.getResponses()
                .addApiResponse(status, resposta);
    }
}