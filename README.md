# 🛍️ shoppingApp

A clean, responsive e-commerce Android app built with **MVVM architecture** that fetches products from the [DummyJSON API](https://dummyjson.com/docs/products) and supports **pagination**, **real-time search**, **price sorting**, and a **persistent wishlist**.


---

##  Screenshots

| Products & Wishlist Badge | Live Search | Price Sorting | Favourites |
|:---:|:---:|:---:|:---:|
| <img width="200" alt="Products" src="https://github.com/user-attachments/assets/59f4b366-63cc-4b1b-a049-94a1b826733f" /> | <img width="200" alt="Live Search" src="https://github.com/user-attachments/assets/9d51d53f-88a5-4558-a192-a324cc404eaf" /> | <img width="200" alt="Price Sorting" src="https://github.com/user-attachments/assets/f2507493-9906-43f9-b31f-cad0f2beb56a" /> | <img width="200" alt="Favourites" src="https://github.com/user-attachments/assets/0e5fc162-006a-40be-b6c8-d775f81fd46b" /> |

###  Pagination (API Response)

**First page:** `limit=5&skip=0`

<img width="800" alt="Pagination skip=0" src="https://github.com/user-attachments/assets/950a2092-5456-4038-9ce3-3d546ea3c1fd" />

**Next page while scrolling:** `limit=5&skip=10`

<img width="800" alt="Pagination skip=10" src="https://github.com/user-attachments/assets/f267d7b1-5dc3-4f81-b978-500b4bce06ee" />

---

##  Key Features

- ** Paginated Product Feed**
  Uses the DummyJSON `/products` endpoint with `limit=5` and `skip` parameters. The next page loads automatically as you scroll near the bottom, instead of fetching everything at once.

- ** Live Search with Debounce**
  Filters products as you type, with a **300 ms debounce** to avoid unnecessary list updates on every keystroke.

- ** Price Sorting**
  Sort products **Low → High**, **High → Low**, or reset to the original order, while keeping the active search results intact.

- ** Persistent Wishlist & Badge Counter**
  Save or remove favourite products from any card. A live **badge counter** on the top bar shows how many are saved; tapping it opens a dedicated **Favourites** screen. Favourites survive closing and reopening the app.

---

##  Architecture & Tech Stack

| Area | Details |
|---|---|
| **Language** | Kotlin |
| **Architecture** | MVVM: `AndroidViewModel`, Repository pattern, sealed `ProductState` (`Idle`, `Loading`, `Success`, `Error`) |
| **Reactive State** | Kotlin `StateFlow` for search query, sort order and wishlist; shared between `MainActivity` and `FavouriteFragment` via `activityViewModels()` |
| **Networking** | Retrofit + Gson, OkHttp logging interceptor |
| **Images** | Glide, for image loading and caching |
| **UI** | RecyclerView with a 2-column `GridLayoutManager`, ViewBinding |
| **Local Persistence** | `SharedPreferences` stores favourite product IDs so they survive app restarts |

### Project Structure

```
app/src/main/java/com/example/secondques/
├── MainActivity.kt              # Product list, search, sort, pagination scroll listener
├── data/
│   ├── local/LocalStorage.kt    # SharedPreferences: save / read favourite IDs
│   ├── remote/                  # Retrofit client + API service (limit & skip)
│   └── repository/              # ProductRepository
├── model/                       # Product, ProductResponse
└── views/
    ├── ProductViewModel.kt      # State, pagination, search, sort, favourites
    ├── ProductAdapter.kt        # RecyclerView adapter
    ├── FavouriteFragment.kt     # Favourites screen
    ├── ProductState.kt          # Idle / Loading / Success / Error
    └── SortOrder.kt             # NONE / LOW_TO_HIGH / HIGH_TO_LOW
```

---

##  How Pagination Works

```
Tap "Shop"            → loadProducts()  → GET /products?limit=5&skip=0   → 5 items
Scroll near bottom    → loadProducts()  → GET /products?limit=5&skip=5   → 10 items
...
Server returns []     → isLastPage = true → no more calls
```

`isFetching` prevents duplicate calls while scrolling, and new pages are **appended** to the existing list.

**Network logs:** first page (`skip=0`) and a later page (`skip=10`) loaded while scrolling:


