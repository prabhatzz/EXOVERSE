package com.exoverse.seed;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.SmartLifecycle;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.RegexPatternTypeFilter;

/**
 * The seed must run only when a person starts {@link SeedMain} with {@code --apply}. Spring's own
 * component scan, the same one the application uses, must find nothing in the seed package, and no
 * seed class may be a startup hook.
 */
class SeedIsNeverStartedAutomaticallyTest {

    @Test
    void springComponentScanningFindsNothingInTheSeedPackage() {
        var scanner = new ClassPathScanningCandidateComponentProvider(true);

        assertThat(scanner.findCandidateComponents("com.exoverse.seed")).isEmpty();
    }

    @Test
    void noSeedClassIsAStartupHookOrCarriesAFrameworkAnnotation() throws ClassNotFoundException {
        var scanner = new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new RegexPatternTypeFilter(Pattern.compile(".*")));

        for (var definition : scanner.findCandidateComponents("com.exoverse.seed")) {
            String name = definition.getBeanClassName();
            if (name.endsWith("Test") || name.contains("SeedTestBundles")) {
                continue; // test classes are not part of the application
            }
            Class<?> type = Class.forName(name);
            assertThat(CommandLineRunner.class.isAssignableFrom(type)).as(name).isFalse();
            assertThat(ApplicationRunner.class.isAssignableFrom(type)).as(name).isFalse();
            assertThat(InitializingBean.class.isAssignableFrom(type)).as(name).isFalse();
            assertThat(SmartLifecycle.class.isAssignableFrom(type)).as(name).isFalse();
            assertThat(Arrays.stream(type.getAnnotations())
                    .map(annotation -> annotation.annotationType().getName())
                    .filter(annotation -> annotation.startsWith("org.springframework")))
                    .as(name + " must carry no Spring annotation").isEmpty();
        }
    }

    @Test
    void theApplicationClassDoesNotMentionTheSeed() throws Exception {
        String source = java.nio.file.Files.readString(
                java.nio.file.Path.of("src/main/java/com/exoverse/ExoverseApplication.java"));

        assertThat(source).doesNotContainIgnoringCase("seed");
    }
}
