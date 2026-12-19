package com.qaportfolio.ui;

import com.microsoft.playwright.Route;
import com.qaportfolio.ui.pages.AdminLoginPage;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("ui")
class AdminLoginPageTest extends BaseUiTest {

    @ParameterizedTest
    @ValueSource(ints = {200, 401})
    void loginReturnsPostResponseStatus(int status) {
        page.setDefaultTimeout(2000);
        page.route("**/*", route -> {
            if (route.request().url().endsWith("/admin")) {
                route.fulfill(new Route.FulfillOptions().setContentType("text/html").setBody("""
                        <input id="username">
                        <input id="password">
                        <button id="doLogin" onclick="fetch('/ui-api/auth/login')
                            .then(() => fetch('/ui-api/auth/login', {method: 'POST'}))">Login</button>
                        """));
            } else if (route.request().url().endsWith("/ui-api/auth/login")) {
                route.fulfill(new Route.FulfillOptions().setStatus(
                        route.request().method().equals("POST") ? status : 204));
            } else {
                route.abort();
            }
        });
        page.navigate("http://localhost/admin");

        assertThat(new AdminLoginPage(page).loginAs("user", "password")).isEqualTo(status);
    }
}
