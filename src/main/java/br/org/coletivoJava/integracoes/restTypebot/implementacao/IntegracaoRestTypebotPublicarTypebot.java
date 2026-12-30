package br.org.coletivoJava.integracoes.restTypebot.implementacao;

import br.org.coletivoJava.integracoes.restTypebot.api.InfoIntegracaoRestTypebotBots;
import br.org.coletivoJava.integracoes.restTypebot.api.FabApiRestTypebotBots;
import com.super_bits.modulosSB.SBCore.integracao.libRestClient.implementacao.AcaoApiIntegracaoAbstrato;
import com.super_bits.modulosSB.SBCore.integracao.libRestClient.api.FabTipoAgenteClienteApi;
import com.super_bits.modulosSB.SBCore.modulos.objetos.entidade.basico.ComoUsuario;

@InfoIntegracaoRestTypebotBots(tipo = FabApiRestTypebotBots.PUBLICAR_TYPEBOT)
public class IntegracaoRestTypebotPublicarTypebot
		extends
			AcaoApiIntegracaoAbstrato {

	public IntegracaoRestTypebotPublicarTypebot(
			final FabTipoAgenteClienteApi pTipoAgente,
			final ComoUsuario pUsuario, final java.lang.Object... pParametro) {
		super(FabApiRestTypebotBots.PUBLICAR_TYPEBOT, pTipoAgente, pUsuario,
				pParametro);
	}

	/**
	 * Parâmetro: 0 = typebotId (vai na URL). O publish não tem corpo, mas o
	 * padrão do POST exige que a classe o defina.
	 */
	@Override
	public String gerarCorpoRequisicao() {
		return "";
	}
}