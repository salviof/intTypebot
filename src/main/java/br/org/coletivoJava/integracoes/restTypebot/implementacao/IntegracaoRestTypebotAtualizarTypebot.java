package br.org.coletivoJava.integracoes.restTypebot.implementacao;

import br.org.coletivoJava.integracoes.restTypebot.api.InfoIntegracaoRestTypebotBots;
import br.org.coletivoJava.integracoes.restTypebot.api.FabApiRestTypebotBots;
import com.super_bits.modulosSB.SBCore.integracao.libRestClient.implementacao.AcaoApiIntegracaoAbstrato;
import com.super_bits.modulosSB.SBCore.integracao.libRestClient.api.FabTipoAgenteClienteApi;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.ComoUsuario;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import java.io.StringReader;

@InfoIntegracaoRestTypebotBots(tipo = FabApiRestTypebotBots.ATUALIZAR_TYPEBOT)
public class IntegracaoRestTypebotAtualizarTypebot
		extends
			AcaoApiIntegracaoAbstrato {

	public IntegracaoRestTypebotAtualizarTypebot(
			final FabTipoAgenteClienteApi pTipoAgente,
			final ComoUsuario pUsuario, final java.lang.Object... pParametro) {
		super(FabApiRestTypebotBots.ATUALIZAR_TYPEBOT, pTipoAgente, pUsuario,
				pParametro);
	}

	/**
	 * Parâmetros: 0 = typebotId (vai na URL), 1 = o typebot, como JsonObject
	 * ou texto JSON. Aceita tanto o typebot em si quanto a resposta do
	 * OBTER_TYPEBOT_BY_ID, que já vem como {"typebot": {...}}.
	 */
	@Override
	public String gerarCorpoRequisicao() {
		if (parametros == null || parametros.size() < 2 || parametros.get(1) == null) {
			throw new UnsupportedOperationException("Envie o typebotId e o JSON do typebot");
		}
		Object pTypebot = parametros.get(1);
		JsonObject typebot = pTypebot instanceof JsonObject
				? (JsonObject) pTypebot
				: Json.createReader(new StringReader(pTypebot.toString())).readObject();
		if (typebot.containsKey("typebot")) {
			return typebot.toString();
		}
		return Json.createObjectBuilder().add("typebot", typebot).build().toString();
	}
}