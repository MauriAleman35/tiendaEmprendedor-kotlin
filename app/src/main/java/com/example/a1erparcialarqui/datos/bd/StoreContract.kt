package com.example.a1erparcialarqui.datos.bd



object StoreContract {

    object CategoryTable {
        const val TABLE = "category"
        const val COL_ID = "id"
        const val COL_NAME = "name"

        const val CREATE = """
            CREATE TABLE $TABLE(
                $COL_ID   INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NAME TEXT NOT NULL UNIQUE
            )
        """
    }

    object ProductTable {
        const val TABLE = "product"
        const val COL_ID = "id"
        const val COL_CATEGORY_ID = "category_id"
        const val COL_NAME = "name"
        const val COL_DESC = "description"
        const val COL_PRICE = "price"

        const val CREATE = """
            CREATE TABLE $TABLE(
                $COL_ID           INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_CATEGORY_ID  INTEGER NOT NULL,
                $COL_NAME         TEXT NOT NULL,
                $COL_DESC         TEXT,
                $COL_PRICE        REAL NOT NULL CHECK ($COL_PRICE > 0),
                FOREIGN KEY ($COL_CATEGORY_ID)
                  REFERENCES ${CategoryTable.TABLE}(${CategoryTable.COL_ID})
                  ON UPDATE CASCADE
                  ON DELETE RESTRICT
            )
        """
        const val IDX_CATEGORY = "idx_product_category"
        const val CREATE_IDX = "CREATE INDEX $IDX_CATEGORY ON $TABLE($COL_CATEGORY_ID)"
    }

    object InventoryTable {
        const val TABLE = "inventory"
        const val COL_ID = "id"
        const val COL_PRODUCT_ID = "product_id"
        const val COL_QTY = "quantity"
        const val COL_LOCATION = "location" // si la quieres INT, cambia a INTEGER

        const val CREATE = """
            CREATE TABLE $TABLE(
                $COL_ID         INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_PRODUCT_ID INTEGER NOT NULL UNIQUE,
                $COL_QTY        INTEGER NOT NULL CHECK ($COL_QTY >= 0) DEFAULT 0,
                $COL_LOCATION   TEXT,
                FOREIGN KEY ($COL_PRODUCT_ID)
                  REFERENCES ${ProductTable.TABLE}(${ProductTable.COL_ID})
                  ON UPDATE CASCADE
                  ON DELETE CASCADE
            )
        """
        const val IDX_PRODUCT = "idx_inventory_product"
        const val CREATE_IDX = "CREATE INDEX $IDX_PRODUCT ON $TABLE($COL_PRODUCT_ID)"
    }

    object PedidoTable {
        const val TABLE = "pedido"
        const val COL_ID = "id"
        const val COL_TOTAL = "total"
        const val COL_ESTADO = "estado" // p.ej. 'Nuevo','Preparación','Enviado','Entregado'

        const val CREATE = """
            CREATE TABLE $TABLE(
                $COL_ID     INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TOTAL  REAL NOT NULL CHECK ($COL_TOTAL >= 0) DEFAULT 0,
                $COL_ESTADO TEXT NOT NULL
            )
        """
        const val IDX_ESTADO = "idx_pedido_estado"
        const val CREATE_IDX = "CREATE INDEX $IDX_ESTADO ON $TABLE($COL_ESTADO)"
    }

    object DetallePedidoTable {
        const val TABLE = "detalle_pedido"
        const val COL_ID = "id"
        const val COL_PEDIDO_ID = "pedido_id"
        const val COL_PRODUCTO_ID = "producto_id"
        const val COL_CANTIDAD = "cantidad"
        const val COL_PRECIO_UNIT = "precio_unitario"

        const val CREATE = """
            CREATE TABLE $TABLE(
                $COL_ID          INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_PEDIDO_ID   INTEGER NOT NULL,
                $COL_PRODUCTO_ID INTEGER NOT NULL,
                $COL_CANTIDAD    INTEGER NOT NULL CHECK ($COL_CANTIDAD > 0),
                $COL_PRECIO_UNIT REAL NOT NULL CHECK ($COL_PRECIO_UNIT > 0),
                FOREIGN KEY ($COL_PEDIDO_ID)
                  REFERENCES ${PedidoTable.TABLE}(${PedidoTable.COL_ID})
                  ON UPDATE CASCADE
                  ON DELETE CASCADE,
                FOREIGN KEY ($COL_PRODUCTO_ID)
                  REFERENCES ${ProductTable.TABLE}(${ProductTable.COL_ID})
                  ON UPDATE CASCADE
                  ON DELETE RESTRICT
            )
        """
        const val IDX_PEDIDO = "idx_detalle_pedido_pedido"
        const val IDX_PRODUCTO = "idx_detalle_pedido_producto"
        const val CREATE_IDX1 = "CREATE INDEX $IDX_PEDIDO ON $TABLE($COL_PEDIDO_ID)"
        const val CREATE_IDX2 = "CREATE INDEX $IDX_PRODUCTO ON $TABLE($COL_PRODUCTO_ID)"
    }
}
