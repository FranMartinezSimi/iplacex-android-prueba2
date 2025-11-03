package com.iplacex.pruebanumero2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.iplacex.pruebanumero2.db.AppDatabase
import com.iplacex.pruebanumero2.model.Item
import com.iplacex.pruebanumero2.ui.theme.PruebaNumero2Theme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PruebaNumero2Theme {
                SuperMarketList()
            }
        }
    }
}

@Composable
fun SuperMarketList() {
    val context = LocalContext.current
    val database = remember { AppDatabase.getDatabase(context) }
    val itemDao = database.itemDao()

    val items by itemDao.getAllItems().collectAsState(initial = emptyList())

    var showCreateItem by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    if (showCreateItem) {
        CreateItem(
            onItemCreated = { itemName ->
                scope.launch {
                    itemDao.insert(Item(nombre = itemName, comprado = false))
                }
                showCreateItem = false
            },
            onCancel = {
                showCreateItem = false
            }
        )
    } else {
        ItemListScreen(
            items = items,
            onDeleteItem = { item ->
                scope.launch {
                    itemDao.delete(item.id)
                }
            },
            onTogglePurchased = { item ->
                scope.launch {
                    itemDao.update(item.copy(comprado = !item.comprado))
                }
            },
            onCreateClick = {
                showCreateItem = true
            }
        )
    }
}

@Composable
fun ItemListScreen(
    items: List<Item>,
    onDeleteItem: (Item) -> Unit,
    onTogglePurchased: (Item) -> Unit,
    onCreateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreateClick,
                containerColor = Color.Blue,
                contentColor = Color.White
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Crear elemento"
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.shopping_list),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            if (items.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Image(
                            modifier = Modifier.width(100.dp).height(100.dp),
                            painter = painterResource(R.drawable.shopping_cart_24px),
                            contentDescription = "Carrito vacío",
                            colorFilter = ColorFilter.tint(Color.Gray)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = stringResource(R.string.no_products),
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.Gray
                        )
                        Text(
                            text = stringResource(R.string.press_to_add),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(items) { item ->
                        ItemCard(
                            item = item,
                            onDelete = { onDeleteItem(item) },
                            onTogglePurchased = { onTogglePurchased(item) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ItemCard(
    item: Item,
    onDelete: () -> Unit,
    onTogglePurchased: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (item.comprado)
                MaterialTheme.colorScheme.surfaceVariant
            else
                MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onTogglePurchased,
                modifier = Modifier.padding(end = 8.dp)
            ) {
                Icon(
                    imageVector = if (item.comprado) Icons.Default.Check else Icons.Default.ShoppingCart,
                    contentDescription = if (item.comprado)
                        stringResource(R.string.purchased)
                    else
                        stringResource(R.string.not_purchased),
                    tint = if (item.comprado) Color.Green else Color.Blue
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.nombre,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (item.comprado) Color.Gray else Color.Black
                )
                Text(
                    text = if (item.comprado)
                        stringResource(R.string.purchased)
                    else
                        stringResource(R.string.not_purchased),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (item.comprado) Color.Green else Color.Blue
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.delete),
                    tint = Color.Red
                )
            }
        }
    }
}

@Preview
@Composable
fun CreateItem(
    onItemCreated: (String) -> Unit = {},
    onCancel: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var item by remember { mutableStateOf("") }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                modifier = Modifier.width(140.dp).height(140.dp),
                painter = painterResource(R.drawable.shopping_cart_24px),
                contentDescription = "Carrito de compras",
                colorFilter = ColorFilter.tint(Color.Black)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.add_product),
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(16.dp))
            TextField(
                value = item,
                onValueChange = { item = it },
                modifier = Modifier.fillMaxWidth(0.8f),
                label = { Text(stringResource(R.string.product_name)) }
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    if (item.isNotBlank()) {
                        onItemCreated(item)
                        item = ""
                    }
                },
                modifier = Modifier.fillMaxWidth(0.8f).height(48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Blue,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(0.dp),
                enabled = item.isNotBlank()
            ) {
                Text(stringResource(R.string.add_element))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onCancel,
                modifier = Modifier.fillMaxWidth(0.8f).height(48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Gray,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(0.dp)
            ) {
                Text(stringResource(R.string.cancel))
            }
        }
    }
}
