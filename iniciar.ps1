$servicos = @(
    "email-service", "fiscal-service", "entrega-service", "pagamento-service",
    "produtos-service", "cep-service", "gerenciador-eventos", "loja-web"
)

foreach ($servico in $servicos) {
    Start-Process powershell -ArgumentList "-NoExit", "-Command", "chcp 65001 > `$null; `$Host.UI.RawUI.WindowTitle='$servico'; java -jar $PSScriptRoot\$servico\target\$servico.jar"
    Start-Sleep -Milliseconds 800
}
