<#include "layout/header.ftl">

<h2 style="margin-top:0; color:#333;">Нова книга додана до каталогу</h2>

<div style="background:#f9f9f9; border-left:4px solid #4CAF50;
            padding:15px; margin:20px 0;">
    <p style="margin:5px 0;"><b>Назва:</b> ${title}</p>
    <p style="margin:5px 0;"><b>Автор:</b> ${author}</p>
    <p style="margin:5px 0;"><b>Рік:</b> ${year}</p>
</div>

<#assign yearClean = year?replace("[^0-9]", "", "r")>
<#if yearClean?has_content && yearClean?number < 2000>
    <p style="color:#a36b00;"><b>⚠ Раритетне видання!</b></p>
</#if>

<p><b>Дата додавання:</b> ${added?string("yyyy-MM-dd HH:mm")}</p>

<a href="http://localhost:8080/comments?bookId=${id?if_exists}"
   style="background:#4CAF50; color:white; padding:10px 18px;
          text-decoration:none; border-radius:5px; display:inline-block; margin-top:8px;">
    Переглянути книгу
</a>

<#include "layout/footer.ftl">