# Locação de eventos — projeto acadêmico

Aplicação Java com Spring Boot e Thymeleaf para simular a locação de eventos. O README geral do repositório descreve cálculo de valor base, desconto, valor final e classificação de evento.

## Estrutura e execução

O projeto Maven fica em `LocacaoEvento-SpringBoot/LocacaoEvento`, dentro do repositório. O `pom.xml` declara Java 17 e Spring Boot 4.0.5.

```sh
cd LocacaoEvento-SpringBoot/LocacaoEvento
mvn spring-boot:run
```

O README geral indica o endereço `http://localhost:8080/locacao`. Esta execução e o resultado ainda não foram verificados nesta revisão.

## Verificação e autoria

O `pom.xml` declara dependências para testes. Os testes disponíveis e a contribuição individual precisam ser conferidos antes de divulgar resultados ou atribuições detalhadas.

## Demonstração da regra de preço

O formulário usa GET em `/locacao` e envia POST a `/resultados`. O programa `VerifyPricing.java` exercita o modelo sem servidor ou bibliotecas externas. Na raiz deste projeto Maven:

```powershell
New-Item -ItemType Directory -Force target/portfolio-check | Out-Null
javac -encoding UTF-8 -d target/portfolio-check VerifyPricing.java src/main/java/com/ifsp/br/estudo1/model/Evento.java
java -cp target/portfolio-check VerifyPricing
```

Os casos cobrem os limites de desconto (R$ 1.000 e R$ 3.000) e mudança de porte (50/51 e 150/151 convidados). A simulação usa números fictícios. O modelo usa `double` e entradas inteiras. Uma evolução para uso real pediria validação de faixa e representação decimal explícita de valores monetários.
