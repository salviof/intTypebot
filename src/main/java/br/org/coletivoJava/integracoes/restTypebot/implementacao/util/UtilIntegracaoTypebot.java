/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.org.coletivoJava.integracoes.restTypebot.implementacao.util;

import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObject;
import jakarta.json.JsonValue;
import java.security.SecureRandom;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;

/**
 *
 * @author salvio
 */
public class UtilIntegracaoTypebot {

    public static boolean isContemVariavelProgramada(JsonObject botJson, final String pNomeVariavel, final String P_VALOR) {
        if (botJson == null) {
            return false;
        }

        // 1 — Busca o ID da variável INTEGRAR_DADOS
        String integrarVarId = botJson.getJsonArray("variables")
                .stream()
                .map(JsonObject.class::cast)
                .filter(v -> pNomeVariavel.equals(v.getString("name", null)))
                .findFirst()
                .map(v -> v.getString("id", null))
                .filter(Objects::nonNull)
                .orElse(null);

        if (integrarVarId == null) {
            return false; // variável não existe → padrão false
        }

        // 2 — Verifica se existe algum "Set variable" que define ela como true
        return botJson.getJsonArray("groups")
                .stream()
                .map(JsonObject.class::cast)
                .map(g -> g.getJsonArray("blocks"))
                .filter(Objects::nonNull)
                .flatMap(blocks -> blocks.getValuesAs(JsonObject.class).stream())
                .filter(block -> "Set variable".equals(block.getString("type", null)))
                .map(block -> block.getJsonObject("options"))
                .filter(Objects::nonNull)
                .anyMatch(options -> {
                    String varId = options.getString("variableId", null);
                    String expression = options.getString("expressionToEvaluate", "").trim();

                    return integrarVarId.equals(varId)
                            && (P_VALOR.equalsIgnoreCase(expression) || "True".equals(expression));
                });
    }

    public static boolean isIntegrarDadosTrue(JsonObject botJson) {
        return isContemVariavelProgramada(botJson, "INTEGRAR_DADOS", "true");
    }

    private static final String TIPO_BLOCO_WEBHOOK = "Webhook";
    private static final String TIPO_BLOCO_REDIRECT = "Redirect";
    private static final String CARACTERES_ID = "abcdefghijklmnopqrstuvwxyz0123456789";
    private static final SecureRandom GERADOR_ID = new SecureRandom();

    /**
     * Coloca um bloco Webhook (POST para pUrlWebhook, com o corpo padrão do
     * Typebot, que leva as respostas) em cada ponto onde o fluxo termina. Só
     * altera o JSON: quem chama grava com ATUALIZAR_TYPEBOT e publica com
     * PUBLICAR_TYPEBOT.
     *
     * Um fluxo termina no fim de um grupo cujo último bloco não tem saída
     * (numa escolha, quando alguma opção não tem saída) e num Redirect que abre
     * na mesma aba, que tira a pessoa do chat: ali o webhook entra antes dele.
     *
     * @param pTypebot o typebot, ou a resposta do OBTER_TYPEBOT_BY_ID
     * ({"typebot": {...}}), que volta no mesmo formato
     * @param pUrlWebhook endereço que recebe o aviso de fim do fluxo
     * @return o typebot alterado, ou nulo se já existe um webhook para essa URL
     * ou se não há onde colocar
     */
    public static JsonObject adicionarWebhookNosFinais(JsonObject pTypebot, String pUrlWebhook) {
        return adicionarWebhookNosFinais(pTypebot, pUrlWebhook, Collections.<String, String>emptyMap());
    }

    /**
     * Igual a {@link #adicionarWebhookNosFinais(JsonObject, String)}, com os
     * headers enviados em cada webhook, como o CODIGO_ACESSO que o /leadAdd do
     * CRM exige em produção. Os valores ficam gravados no fluxo do Typebot,
     * visíveis para quem edita o fluxo.
     */
    public static JsonObject adicionarWebhookNosFinais(JsonObject pTypebot, String pUrlWebhook, Map<String, String> pHeaders) {
        Map<String, String> headers = pHeaders == null ? Collections.<String, String>emptyMap() : pHeaders;
        if (pTypebot == null || pUrlWebhook == null || pUrlWebhook.trim().isEmpty()) {
            return null;
        }
        if (pTypebot.containsKey("typebot") && pTypebot.get("typebot").getValueType() == JsonValue.ValueType.OBJECT) {
            JsonObject typebotAlterado = adicionarWebhookNosFinais(pTypebot.getJsonObject("typebot"), pUrlWebhook, headers);
            return typebotAlterado == null ? null
                    : Json.createObjectBuilder(pTypebot).add("typebot", typebotAlterado).build();
        }
        JsonArray grupos = pTypebot.getJsonArray("groups");
        if (grupos == null) {
            return null;
        }
        String url = pUrlWebhook.trim();
        if (isContemWebhook(grupos, url)) {
            return null;
        }

        boolean alterado = false;
        JsonArrayBuilder novosGrupos = Json.createArrayBuilder();
        for (JsonObject grupo : grupos.getValuesAs(JsonObject.class)) {
            JsonArray blocos = grupo.getJsonArray("blocks");
            if (blocos == null || blocos.isEmpty()) {
                novosGrupos.add(grupo);
                continue;
            }
            JsonArrayBuilder novosBlocos = Json.createArrayBuilder();
            boolean grupoAlterado = false;
            for (JsonObject bloco : blocos.getValuesAs(JsonObject.class)) {
                if (isRedirectMesmaAba(bloco)) {
                    novosBlocos.add(gerarBlocoWebhook(url, headers));
                    grupoAlterado = true;
                }
                novosBlocos.add(bloco);
            }
            if (isTerminaFluxo(blocos.getJsonObject(blocos.size() - 1))) {
                novosBlocos.add(gerarBlocoWebhook(url, headers));
                grupoAlterado = true;
            }
            if (grupoAlterado) {
                alterado = true;
                novosGrupos.add(Json.createObjectBuilder(grupo).add("blocks", novosBlocos).build());
            } else {
                novosGrupos.add(grupo);
            }
        }
        return alterado ? Json.createObjectBuilder(pTypebot).add("groups", novosGrupos).build() : null;
    }

    private static boolean isContemWebhook(JsonArray pGrupos, String pUrl) {
        for (JsonObject grupo : pGrupos.getValuesAs(JsonObject.class)) {
            JsonArray blocos = grupo.getJsonArray("blocks");
            if (blocos == null) {
                continue;
            }
            for (JsonObject bloco : blocos.getValuesAs(JsonObject.class)) {
                if (!TIPO_BLOCO_WEBHOOK.equals(bloco.getString("type", null))) {
                    continue;
                }
                JsonObject opcoes = getObjeto(bloco, "options");
                JsonObject webhook = opcoes == null ? null : getObjeto(opcoes, "webhook");
                if (webhook != null && pUrl.equalsIgnoreCase(webhook.getString("url", "").trim())) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * O último bloco de um grupo encerra o fluxo quando não leva a outro
     * grupo. Redirect na mesma aba já recebe o webhook antes dele.
     */
    private static boolean isTerminaFluxo(JsonObject pBloco) {
        String tipo = pBloco.getString("type", "");
        if ("Jump".equals(tipo) || "Typebot link".equals(tipo) || isRedirectMesmaAba(pBloco)) {
            return false;
        }
        if (isTemSaida(pBloco)) {
            return false;
        }
        JsonArray itens = pBloco.containsKey("items") && pBloco.get("items").getValueType() == JsonValue.ValueType.ARRAY
                ? pBloco.getJsonArray("items") : null;
        if (itens == null || itens.isEmpty() || "Condition".equals(tipo)) {
            // numa condição, quando nenhuma é atendida o fluxo segue no grupo
            return true;
        }
        for (JsonObject item : itens.getValuesAs(JsonObject.class)) {
            if (!isTemSaida(item)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isRedirectMesmaAba(JsonObject pBloco) {
        if (!TIPO_BLOCO_REDIRECT.equals(pBloco.getString("type", null))) {
            return false;
        }
        JsonObject opcoes = getObjeto(pBloco, "options");
        return opcoes == null || !opcoes.getBoolean("isNewTab", false);
    }

    private static boolean isTemSaida(JsonObject pObjeto) {
        return pObjeto.containsKey("outgoingEdgeId")
                && pObjeto.get("outgoingEdgeId").getValueType() == JsonValue.ValueType.STRING
                && !pObjeto.getString("outgoingEdgeId").isEmpty();
    }

    private static JsonObject getObjeto(JsonObject pPai, String pChave) {
        return pPai.containsKey(pChave) && pPai.get(pChave).getValueType() == JsonValue.ValueType.OBJECT
                ? pPai.getJsonObject(pChave) : null;
    }

    private static JsonObject gerarBlocoWebhook(String pUrl, Map<String, String> pHeaders) {
        JsonArrayBuilder headers = Json.createArrayBuilder();
        for (Map.Entry<String, String> header : pHeaders.entrySet()) {
            headers.add(Json.createObjectBuilder()
                    .add("id", gerarId())
                    .add("key", header.getKey())
                    .add("value", header.getValue() == null ? "" : header.getValue()));
        }
        return Json.createObjectBuilder()
                .add("id", gerarId())
                .add("type", TIPO_BLOCO_WEBHOOK)
                .add("options", Json.createObjectBuilder()
                        .add("webhook", Json.createObjectBuilder()
                                .add("url", pUrl)
                                .add("method", "POST")
                                .add("headers", headers))
                        .add("isCustomBody", false))
                .build();
    }

    /**
     * Id no formato dos ids do Typebot: "c" seguido de 23 letras ou números.
     */
    private static String gerarId() {
        StringBuilder id = new StringBuilder("c");
        for (int i = 0; i < 23; i++) {
            id.append(CARACTERES_ID.charAt(GERADOR_ID.nextInt(CARACTERES_ID.length())));
        }
        return id.toString();
    }
}
