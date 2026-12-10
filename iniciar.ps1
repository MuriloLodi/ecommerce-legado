$servicos = @(
    "email-service", "fiscal-service", "entrega-service", "pagamento-service",
    "produtos-service", "cep-service", "gerenciador-eventos", "loja-web"
)

foreach ($servico in $servicos) {
    $jar = Join-Path $PSScriptRoot "$servico\target\$servico.jar"
    $comando = "chcp 65001 > `$null; `$Host.UI.RawUI.WindowTitle = '$servico'; java -jar '$jar'"
    Start-Process powershell -WorkingDirectory $PSScriptRoot -ArgumentList "-NoExit", "-Command", $comando
    Start-Sleep -Milliseconds 800
}
