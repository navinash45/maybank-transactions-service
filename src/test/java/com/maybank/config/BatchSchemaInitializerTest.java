package com.maybank.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.datasource.init.ScriptUtils;

import javax.sql.DataSource;
import java.sql.Connection;

import static org.mockito.Mockito.*;

public class BatchSchemaInitializerTest {

	private DataSource dataSource;
	private Connection connection;
	private BatchSchemaInitializer initializer;

	@BeforeEach
	void setup() throws Exception {
		dataSource = mock(DataSource.class);
		connection = mock(Connection.class);
		when(dataSource.getConnection()).thenReturn(connection);
		initializer = new BatchSchemaInitializer(dataSource);
	}

	@Test
	void testAfterPropertiesSet_executesSqlScript() throws Exception {
		try (MockedStatic<ScriptUtils> utilities = Mockito.mockStatic(ScriptUtils.class)) {
			utilities.when(() -> ScriptUtils.executeSqlScript((Connection) any(Connection.class),
					(Resource) any(Resource.class))).thenAnswer(invocation -> null);

			initializer.afterPropertiesSet();

			utilities.verify(() -> ScriptUtils.executeSqlScript((Connection) any(Connection.class),
					(Resource) any(Resource.class)));
		}

		verify(connection).close();
		verify(dataSource).getConnection();
	}
}
