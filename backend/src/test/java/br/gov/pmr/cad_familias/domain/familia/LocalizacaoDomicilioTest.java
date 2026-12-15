package br.gov.pmr.cad_familias.domain.familia;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;

class LocalizacaoDomicilioTest {

	private final ObjectMapper mapper = new ObjectMapper();

	@Test
	void desserializaNomeDoEnumEnviadoPeloFrontend() throws Exception {
		assertThat(mapper.readValue("\"ZONA_URBANA\"", LocalizacaoDomicilio.class))
				.isEqualTo(LocalizacaoDomicilio.ZONA_URBANA);
		assertThat(mapper.readValue("\"ZONA_RURAL\"", LocalizacaoDomicilio.class))
				.isEqualTo(LocalizacaoDomicilio.ZONA_RURAL);
		assertThat(mapper.readValue("\"ABRIGO\"", LocalizacaoDomicilio.class))
				.isEqualTo(LocalizacaoDomicilio.ABRIGO);
	}

	@Test
	void serializaComoNomeDoEnum() throws Exception {
		assertThat(mapper.writeValueAsString(LocalizacaoDomicilio.ZONA_URBANA))
				.isEqualTo("\"ZONA_URBANA\"");
	}

	@Test
	void aceitaCodigoAntigoNaLeitura() throws Exception {
		assertThat(mapper.readValue("\"zonaUrbana\"", LocalizacaoDomicilio.class))
				.isEqualTo(LocalizacaoDomicilio.ZONA_URBANA);
	}

	@Test
	void valorInvalidoFalhaEmVezDeVirarNull() {
		assertThatThrownBy(() -> mapper.readValue("\"URBANA\"", LocalizacaoDomicilio.class))
				.hasRootCauseInstanceOf(IllegalArgumentException.class)
				.hasStackTraceContaining("Localização do domicílio inválida");
	}
}
