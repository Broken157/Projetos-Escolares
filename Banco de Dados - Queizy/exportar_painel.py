"""Exporta somente pedidos e itens fictícios das duas cargas versionadas."""

import argparse
from collections import defaultdict
from decimal import Decimal
import json
from pathlib import Path
import re
import sqlite3


def cents(amount):
    return int(Decimal(str(amount)) * 100)


def snapshot(folder):
    with sqlite3.connect(":memory:") as database:
        database.executescript("""
            CREATE TABLE categoria(idCategoria INTEGER PRIMARY KEY, nome TEXT);
            CREATE TABLE produto(idProduto INTEGER PRIMARY KEY, idFornecedor INTEGER,
                idCategoria INTEGER, nome TEXT, quantidade INTEGER, valorUnitario TEXT);
            CREATE TABLE compra(idCompra INTEGER PRIMARY KEY, idCliente INTEGER,
                idFuncionario INTEGER, dataCompra TEXT, valorTotalCompra TEXT,
                formaPagamento TEXT, finalizada INTEGER);
            CREATE TABLE itemCompra(idItemCompra INTEGER PRIMARY KEY, idProduto INTEGER,
                idCompra INTEGER, quantidade INTEGER, valorTotal TEXT);
        """)
        for name in ("queizy.sql", "dados-demonstracao.sql"):
            sql = (folder / name).read_text(encoding="utf-8-sig")
            inserts = re.findall(
                r"^insert into (?:categoria|produto|compra|itemCompra)\s*\([^)]*\)\s*values\s*[^;]+;",
                sql,
                flags=re.IGNORECASE | re.MULTILINE,
            )
            database.executescript("\n".join(inserts))

        items = defaultdict(list)
        for order_id, product, category, units, total in database.execute("""
            SELECT i.idCompra, p.nome, c.nome, i.quantidade, i.valorTotal
            FROM itemCompra i
            JOIN produto p ON p.idProduto = i.idProduto
            JOIN categoria c ON c.idCategoria = p.idCategoria
            ORDER BY i.idItemCompra
        """):
            items[order_id].append({
                "product": product, "category": category, "units": units, "total": cents(total)
            })
        return [
            {"id": order_id, "date": day, "payment": payment.lower(),
             "closed": bool(closed), "total": cents(total), "items": items[order_id]}
            for order_id, day, payment, closed, total in database.execute("""
                SELECT idCompra, dataCompra, formaPagamento, finalizada, valorTotalCompra
                FROM compra ORDER BY dataCompra, idCompra
            """)
        ]


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("output", type=Path, help="Caminho de destino do JSON público")
    args = parser.parse_args()
    orders = snapshot(Path(__file__).resolve().parent)
    args.output.write_bytes((json.dumps(orders, ensure_ascii=False, indent=2) + "\n").encode("utf-8"))
