# Restaurante de teste — área do restaurante

Contas de **demonstração** para entrar no painel do restaurante (criado na versão 2.2.0). Não são contas do Google
nem de nenhum serviço de fora: existem só no **serviço de reservas** ([backend-sd](../backend-sd/README.md)).
O servidor cria estas contas sozinho toda vez que liga (`semearSalao` em [salao.js](../backend-sd/src/salao.js)),
então elas funcionam tanto **na nuvem** (Render, desde a 2.3.0) quanto no **servidor do PC**.

| Restaurante | E-mail | Senha |
|---|---|---|
| **Bargaço** | `dono.bargaco@rotadosabor.teste` | `Bargaco@2026` |
| **Restaurante Leite** | `dono.leite@rotadosabor.teste` | `Leite@2026` |
| **Kojima** | `dono.kojima@rotadosabor.teste` | `Kojima@2026` |

> A senha fica no servidor só como hash scrypt (`backend-sd/src/contasTeste.json`). Use estas contas apenas para
> teste e apresentação.

## Antes de entrar

**Na nuvem (padrão do app 2.3.x):** nada a fazer; só precisa de internet. O plano gratuito do Render "dorme" sem uso:
o primeiro pedido pode levar até ~1 minuto. Reservas feitas na nuvem somem quando o serviço reinicia (disco temporário).

**No PC (demonstração da sexta com o cluster local):** o app precisa ter sido compilado com
`-PservidorUrl=http://127.0.0.1:3000` (ver [docs/sexta](sexta/README.md)).
1. Ligue o celular no PC pelo cabo USB.
2. Num PowerShell, ligue o servidor de reservas e deixe a janela aberta:
   ```powershell
   cd "D:\Pasta do ClaudeCode\RotaDoSabor\backend-sd"
   ```
   ```powershell
   npm run cluster
   ```
3. Em outro PowerShell, ligue o celular à porta 3000 do PC:
   ```powershell
   & "D:\Android\Sdk\platform-tools\adb.exe" reverse tcp:3000 tcp:3000
   ```

## Entrar como restaurante
1. Na tela de login do app, toque em **Sou restaurante parceiro** (no fim da tela).
2. Digite o e-mail e a senha da tabela acima → **Entrar no painel**.
3. **Aba Reservas:** escolha o dia e veja quem reservou, quantas mesas, o horário e as pessoas. **Cancelar**
   libera a mesa (por exemplo, quando o cliente não aparece).
4. **Aba Salão e mesas:**
   - arraste uma mesa para mudar o lugar dela;
   - **+ Mesa** cria uma mesa nova;
   - toque numa mesa para mudar o nome e os lugares, marcar **Ocupada · 15/30/45/60 min** (tempo de espera) ou
     **Remover mesa**;
   - depois de mexer na planta, toque em **Salvar planta**.
5. **Sair** (no topo) volta ao login de clientes.

## Ver como cliente
1. Entre como cliente (Google ou e-mail), abra **Bargaço → Reservar mesa**.
2. Escolha o dia e o horário: a **planta do salão** aparece. As mesas apagadas já estão reservadas.
3. Toque numa mesa livre, escolha quantas pessoas vão e toque em **Confirmar reserva**.
4. Entre de novo como restaurante: a reserva aparece na aba **Reservas**, no dia escolhido.

## Cadastrar outro restaurante selecionado
Só a equipe do Rota do Sabor cadastra (restaurantes parceiros selecionados). No PowerShell, dentro de `backend-sd` (vale para o servidor do PC; na nuvem a conta extra some quando o serviço reinicia):
```powershell
npm run conta-restaurante -- dono@restaurante.com.br SenhaForte123 leite
```
O último valor é o id do restaurante (`bargaco`, `leite`, `parraxaxa`, `tiopepe`, `bolodorolo`, `mafua`,
`magalhaespizza`, `lupipizzeria`, `rockmyburger`, `boibread`, `kojima`, `yokocho`, `cafetao`, `tokyoscafe`).
Todo restaurante já começa com uma planta padrão de 8 mesas.
