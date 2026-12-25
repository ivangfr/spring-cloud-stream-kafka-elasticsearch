const DATE_FORMATTER = new Intl.DateTimeFormat("en-GB", {
  day: "2-digit",
  month: "short",
  year: "numeric",
  hour: "2-digit",
  minute: "2-digit",
  second: "2-digit",
  hour12: false,
});

let stompClient = null;

function createNewsItem(news) {
  const item = document.createElement("div");
  item.className = "news-insert flex gap-5 p-5";

  const img = document.createElement("img");
  img.src = "img/" + news.category + ".jpg";
  img.alt = news.category;
  img.className = "h-20 w-28 flex-shrink-0 rounded-lg object-cover";

  const content = document.createElement("div");
  content.className = "min-w-0 flex-1";

  const header = document.createElement("div");
  header.className = "mb-1 flex items-start justify-between gap-4";

  const category = document.createElement("span");
  category.className =
    "rounded-full bg-teal-900/40 px-2.5 py-0.5 text-xs font-semibold uppercase tracking-wide text-teal-300 ring-1 ring-teal-700/50";
  category.textContent = news.category.toUpperCase();

  const date = document.createElement("span");
  date.className = "text-xs text-gray-500";
  date.textContent = DATE_FORMATTER.format(new Date(news.datetime));

  const title = document.createElement("h2");
  title.className = "text-lg font-semibold text-gray-100";
  title.textContent = news.title;

  const text = document.createElement("p");
  text.className = "mt-1 text-sm leading-relaxed text-gray-400";
  text.textContent = news.text;

  header.appendChild(category);
  header.appendChild(date);
  content.appendChild(header);
  content.appendChild(title);
  content.appendChild(text);
  item.appendChild(img);
  item.appendChild(content);

  return item;
}

function connect() {
  const webSocketSwitch = document.getElementById("webSocketSwitch");
  const socket = new SockJS("/news-websocket");
  stompClient = Stomp.over(socket);

  stompClient.connect(
    {},
    function (frame) {
      console.log("Connected: " + frame);
      stompClient.subscribe("/topic/news", function (news) {
        const newsBody = JSON.parse(news.body);
        const newsItem = createNewsItem(newsBody);
        document.getElementById("newsList").prepend(newsItem);
      });
      webSocketSwitch.disabled = false;
    },
    function () {
      console.log("Unable to connect to Websocket!");
      webSocketSwitch.disabled = true;
    }
  );
}

function disconnect() {
  if (stompClient !== null) {
    stompClient.disconnect();
  }
  console.log("Disconnected");
}

document.addEventListener("DOMContentLoaded", function () {
  const webSocketSwitch = document.getElementById("webSocketSwitch");
  webSocketSwitch.addEventListener("change", function () {
    if (webSocketSwitch.checked) {
      connect();
    } else {
      disconnect();
    }
  });
});

connect();
