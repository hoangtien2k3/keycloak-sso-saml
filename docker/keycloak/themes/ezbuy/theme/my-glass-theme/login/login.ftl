<#import "template.ftl" as layout>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${msg("loginTitle",(realm.displayName!""))}</title>
    <#if properties.styles?has_content>
        <#list properties.styles?split(' ') as style>
            <link href="${url.resourcesPath}/${style}" rel="stylesheet" />
        </#list>
    </#if>
</head>
<body>
    <!-- Decorative Background Shapes -->
    <div class="shape shape-1"></div>
    <div class="shape shape-2"></div>
    <div class="shape shape-3"></div>

    <div class="login-container">
        <div class="login-header">
            <!-- Keycloak Icon -->
            <svg class="keycloak-icon" viewBox="0 0 100 100" fill="none" xmlns="http://www.w3.org/2000/svg">
                <path d="M50 10C27.9 10 10 27.9 10 50C10 72.1 27.9 90 50 90C72.1 90 90 72.1 90 50C90 27.9 72.1 10 50 10ZM50 82C32.3 82 18 67.7 18 50C18 32.3 32.3 18 50 18C67.7 18 82 32.3 82 50C82 67.7 67.7 82 50 82Z" fill="white" fill-opacity="0.9"/>
                <path d="M65 35H35V45H45V65H55V45H65V35Z" fill="#ffd700"/>
            </svg>
            <h1>${msg("loginTitleHtml",(realm.displayNameHtml!""))?no_esc}</h1>
            <p>Sign in to your account to continue</p>
        </div>

        <#if message?has_content && (message.type != 'warning' || !isAppInitiatedAction??)>
            <div class="alert-error">
                <span class="pficon pficon-error-circle-o"></span>
                <span class="kc-feedback-text">${kcSanitize(message.summary)?no_esc}</span>
            </div>
        </#if>

        <form id="kc-form-login" onsubmit="login.disabled = true; return true;" action="${url.loginAction}" method="post">
            <div class="form-group">
                <label for="username" class="form-label"><#if !realm.loginWithEmailAllowed>${msg("username")}<#elseif !realm.registrationEmailAsUsername>${msg("usernameOrEmail")}<#else>${msg("email")}</#if></label>
                <input type="text" id="username" name="username" class="form-control" placeholder="<#if !realm.loginWithEmailAllowed>${msg("username")}<#elseif !realm.registrationEmailAsUsername>${msg("usernameOrEmail")}<#else>${msg("email")}</#if>" value="${(login.username!'')}" autofocus autocomplete="off" />
            </div>

            <div class="form-group">
                <label for="password" class="form-label">${msg("password")}</label>
                <input type="password" id="password" name="password" class="form-control" placeholder="${msg("password")}" autocomplete="off" />
            </div>

            <button type="submit" name="login" id="kc-login" class="btn-submit">${msg("doLogIn")}</button>
        </form>

        <div class="form-footer">
            <#if realm.password && realm.registrationAllowed && !registrationDisabled??>
                <p>${msg("noAccount")} <a href="${url.registrationUrl}">${msg("doRegister")}</a></p>
            </#if>
            <#if realm.resetPasswordAllowed>
                <p style="margin-top: 10px;"><a href="${url.loginResetCredentialsUrl}">${msg("doForgotPassword")}</a></p>
            </#if>
        </div>
    </div>
</body>
</html>
