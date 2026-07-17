<!DOCTYPE html>
<html>
<head>
    <style>
        body{
            font-family: Arial;
        }

        table{
            width:100%;
            border-collapse: collapse;
        }

        th,td{
            border:1px solid black;
            padding:8px;
        }
    </style>
</head>

<body>

<h2>Invoice</h2>

<p>
Order Id : ${orderId}
</p>



<table>

<tr>
<th>Product ID</th>
<th>Product</th>
<th>Price</th>
<th>Qty</th>
</tr>


<tr>
<td>${productId}</td>
<td>${productName}</td>
<td>${productPrice}</td>
<td>${quantity}</td>
</tr>


</table>

<h3>Total : ${total}</h3>

</body>
</html>