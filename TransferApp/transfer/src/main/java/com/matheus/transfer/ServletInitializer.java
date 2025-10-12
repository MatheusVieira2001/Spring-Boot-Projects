package com.matheus.transfer;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * Esta classe é usada para inicializar o contexto do servlet ao implantar a aplicação como um arquivo WAR.
 */
public class ServletInitializer extends SpringBootServletInitializer {

	/**
	 * Configura a aplicação.
	 *
	 * @param application o construtor da aplicação
	 * @return o construtor da aplicação
	 */
	@Override
	protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
		return application.sources(TransferApplication.class);
	}

}
