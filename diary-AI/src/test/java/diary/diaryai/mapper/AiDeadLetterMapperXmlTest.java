package diary.diaryai.mapper;

import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.Configuration;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.lang.reflect.Method;

import static org.assertj.core.api.Assertions.assertThat;

class AiDeadLetterMapperXmlTest {

    @Test
    void shouldDeclareStatementForEveryMapperMethod() throws Exception {
        Configuration configuration = new Configuration();
        configuration.addMapper(AiDeadLetterMapper.class);
        String resource = "mapper/AiDeadLetterMapper.xml";
        try (InputStream input = Resources.getResourceAsStream(resource)) {
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }

        for (Method method : AiDeadLetterMapper.class.getDeclaredMethods()) {
            assertThat(configuration.hasStatement(AiDeadLetterMapper.class.getName() + "." + method.getName()))
                    .as("MyBatis statement for %s", method.getName()).isTrue();
        }
    }
}
