/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.org.coletivoJava.integracoes.restTypebot.implementacao.util;

import com.super_bits.modulosSB.SBCore.UtilGeral.UtilCRCStringFiltros;
import com.super_bits.modulosSB.SBCore.integracao.libRestClient.WS.conexaoWebServiceClient.RespostaWebServiceSimples;

/**
 *
 * @author salvio
 */
public class UtilIntegracaoTypebotRespostaTratamentoFino {

    public static void tratamentoFino(RespostaWebServiceSimples pRespostaWSSemTratamento) {

        if (pRespostaWSSemTratamento.isSucesso()) {
            if (pRespostaWSSemTratamento.getResposta() == null || !UtilCRCStringFiltros.getPrimeirasXLetrasDaString(pRespostaWSSemTratamento.getResposta(), 5).contains("{")) {
                pRespostaWSSemTratamento.addErro("Esperado uma resposta com Json válido");
            }
        }

    }

}
