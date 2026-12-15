package br.gov.pmr.cad_familias.domain.familia;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum LocalizacaoDomicilio {

	ZONA_URBANA("zonaUrbana", "Zona Urbana"),
	ZONA_RURAL("zonaRural", "Zona Rural"),
	ABRIGO("abrigo", "Abrigo");
			
	private final String descricao;
	
	private final String codigo;
	
	private LocalizacaoDomicilio(String codigo, String descricao) {
		this.descricao = descricao;
		this.codigo = codigo;
	}
	
	public String getDescricao() {
		return descricao;
	}
	
	public String getCodigo() {
		return codigo;
	}
	/**
	 * Contrato JSON é o nome do enum (ZONA_URBANA, ZONA_RURAL, ABRIGO),
	 * igual ao banco e ao frontend. Os códigos antigos (zonaUrbana etc.)
	 * continuam aceitos na leitura; valor desconhecido falha em vez de
	 * virar null silenciosamente.
	 */
	@JsonCreator
	public static LocalizacaoDomicilio fromCodigo(String codigo) {
		if (codigo == null || codigo.isBlank()) {
			return null;
		}
		for (LocalizacaoDomicilio localizacao : LocalizacaoDomicilio.values()) {
			if (localizacao.name().equalsIgnoreCase(codigo)
					|| localizacao.getCodigo().equalsIgnoreCase(codigo)) {
				return localizacao;
			}
		}
		throw new IllegalArgumentException(
				"Localização do domicílio inválida: '" + codigo
						+ "'. Valores aceitos: ZONA_URBANA, ZONA_RURAL, ABRIGO.");
	}
}
